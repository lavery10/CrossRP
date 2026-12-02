package com.criminal.moscow.gui

import android.content.Context
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.criminal.moscow.R
import com.criminal.moscow.core.Samp
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.CriminalHudBinding
import com.criminal.moscow.gui.keyboard.Keyboard
import com.criminal.moscow.gui.util.Utils
import kotlin.jvm.internal.Reflection
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.UnsupportedEncodingException
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import com.criminal.moscow.gui.tablet.GameTabletMusic
import com.criminal.moscow.gui.tablet.TabletBridge
import com.criminal.moscow.gui.tablet.TabletMainUI   // ⬅ главное меню планшета

class CriminalHud : NativeGui<CriminalHudBinding>(
    Reflection.getOrCreateKotlinClass(CriminalHudBinding::class.java),
    true, true, true, true
) {

    val bind: CriminalHudBinding = getBinding() as CriminalHudBinding

    external fun SetRadarBgPos(x1: Float, y1: Float, x2: Float, y2: Float)
    external fun SetRadarPos(x1: Float, y1: Float)

    private val smsSwapRegex =
        Regex("""\b(?i)(смс|sms)\b\s*\(\s*([^)]+?)\s*\)\s*\(\s*(\d+)\s*\)""")

    private val ONLINE_URL = "http://wh27264.web2.maze-tech.ru/cache/status.php"
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(5, TimeUnit.SECONDS)
        .build()
    private var onlineScheduler: ScheduledExecutorService? = null

    // HP/Armor animation cache
    private var lastHp = -1
    private var lastArmor = -1

    external fun SendChatMessage(str: ByteArray?)
    external fun SendChatButton(buttonID: Int)
    external fun ToggleKeyBoard(toggle: Boolean)
    external fun onWeaponChanged()
    external fun isAndroidKeyboard(): Boolean
    external fun clickCameraMode()
    external fun clickHudBtn(btn: Int)
    external fun ClickEnterPassengerButton()   // 🔹 native для пассажирской кнопки

    // ID игрока (локально)
    private var playerId: Int = -1

    private var cursorPos: Int = 0
    private lateinit var customKb: Keyboard
    private var isChatKeyboardVisible: Boolean = false
    private var isHudSetPos: Boolean = false

    // история сообщений
    private val messageHistory = mutableListOf<String>()
    private var historyIndex = -1

    // чат
    var chat_lines: MutableList<ChatMessage> = mutableListOf()
    var chatAdapter = ChatAdapter(activity, chat_lines)

    // Часы
    private val clockHandler = Handler(Looper.getMainLooper())
    private var clockRunnable: Runnable? = null
    private val timeFmt = SimpleDateFormat("HH:mm dd:MM.yy", Locale.getDefault())

    // UI-хендлер для планшета
    private val ui = Handler(Looper.getMainLooper())

    // Главное меню планшета (музыка / телефон)
    private val tabletMainUI by lazy {
        TabletMainUI(
            activity = activity,
            onMusicClick = {
                // как раньше: открываем музыкальный UI
                try {
                    GameTabletMusic.updateActivity(activity)
                    TabletBridge.toggle()
                } catch (_: Throwable) {}
            },
            onPhoneClick = {
                // сюда потом подвяжем телефон (CallContactScreen / список контактов)
                // пример: TabletBridge.openPhone()
            }
        )
    }

    // отслеживание планшета и спидометра
    private var tabletWatchRunning = false
    private var speedoView: View? = null
    private var prevSpeedoVisibility: Int = View.GONE

    private fun sendCommand(cmd: String) {
        try {
            SendChatMessage(cmd.toByteArray(charset("windows-1251")))
        } catch (_: UnsupportedEncodingException) {
        }
    }

    init {
        activity.runOnUiThread {
            startOnlinePolling(5) // каждые 5 сек

            customKb = Keyboard(activity, bind.root, Keyboard.OnSendListener { raw ->
                val text = raw.trim()
                if (text.isEmpty()) return@OnSendListener
                try {
                    SendChatMessage(text.toByteArray(charset("windows-1251")))
                } catch (_: UnsupportedEncodingException) {
                }
                if (messageHistory.isEmpty() || messageHistory.last() != text) {
                    messageHistory += text
                }
                historyIndex = -1
                bind.chatInput.setText("")
                bind.inputContainer.visibility = View.GONE
                cursorPos = 0
                customKb.toggle(false)
                isChatKeyboardVisible = false
                Samp.ADMIN_RECON?.onKeyboardVisibilityChanged(false)
            })

            // ник (первичное применение без ID)
            applyNicknameWithId()

            // кнопки HUD
            bind.cameraBtn.setOnClickListener { clickCameraMode() }

            bind.menuBtn.setOnClickListener {
                Samp.getInstance().showMenu()
                Samp.getInstance().togglePlayer(1)
            }

            // Оружие — как и было
            bind.radarWeapon.setOnClickListener { onWeaponChanged() }

            // Хорн (если есть в разметке)
            val horn = bind.root.findViewById<View>(R.id.hornbtn)
            horn?.setOnClickListener { v ->
                v.isEnabled = false
                v.animate()
                    .scaleX(0.92f).scaleY(0.92f).alpha(0.9f)
                    .setDuration(80)
                    .withEndAction {
                        v.animate()
                            .scaleX(1f).scaleY(1f).alpha(1f)
                            .setDuration(120)
                            .setInterpolator(DecelerateInterpolator())
                            .withEndAction {
                                sendCommand("/cross")
                                v.isEnabled = true
                            }
                            .start()
                    }
                    .start()
            }

            // 🔹 ПАССАЖИРСКАЯ КНОПКА (test): ID = passengerBtn в layout'е
            val passengerBtn = bind.root.findViewById<View>(R.id.passengerBtn)
            passengerBtn?.setOnClickListener { v ->
                v.isEnabled = false
                v.animate()
                    .scaleX(0.92f).scaleY(0.92f).alpha(0.9f)
                    .setDuration(80)
                    .withEndAction {
                        v.animate()
                            .scaleX(1f).scaleY(1f).alpha(1f)
                            .setDuration(120)
                            .setInterpolator(DecelerateInterpolator())
                            .withEndAction {
                                // JNI → C++ → GoEnterVehicle(true)
                                ClickEnterPassengerButton()
                                v.isEnabled = true
                            }
                            .start()
                    }
                    .start()
            }

            // КНОПКИ БЕЗ ДЕЙСТВИЯ -> ЛЮБЫЕ КОМАНДЫ (заглушки) + планшет как в Menu
            bind.inventoryBtn.setOnClickListener { sendCommand("/inv") }
            bind.shopBtn.setOnClickListener { sendCommand("/donate") }

            // ПЛАНШЕТ: теперь открываем ГЛАВНОЕ МЕНЮ планшета
            bind.tabletBtn.setOnClickListener {
                openTabletFromHud()
            }

            bind.questBtn.setOnClickListener { sendCommand("/quest") }
            bind.gpsButton.setOnClickListener { sendCommand("/gps") }
            bind.battlePassButton.setOnClickListener { sendCommand("/battlepass") }
            bind.promoCodeContainer.setOnClickListener { sendCommand("/promo") }

            // позиционирование радара по новому диску
            bind.radarDisk.post {
                if (isHudSetPos) return@post
                SetRadarBgPos(
                    bind.radarDisk.x,
                    bind.radarDisk.y,
                    bind.radarDisk.x + bind.radarDisk.width,
                    bind.radarDisk.y + bind.radarDisk.height
                )
                val screenwidth: Int = bind.root.width
                val screenheight: Int = bind.root.height
                val real_prcX: Float =
                    ((bind.radarDisk.x + (bind.radarDisk.width / 2f)) / screenwidth) * 100f
                val real_prcY: Float =
                    ((bind.radarDisk.y + (bind.radarDisk.height / 2.2f)) / screenheight) * 100f
                val gtaX = (640 * (real_prcX / 100f))
                val gtaY = (480 * (real_prcY / 100f))
                SetRadarPos(gtaX, gtaY)
                isHudSetPos = true
            }

            // чат
            val mLayoutManager = LinearLayoutManager(activity)
            mLayoutManager.stackFromEnd = true
            bind.chatMessages.layoutManager = mLayoutManager
            bind.chatMessages.adapter = chatAdapter
            chatAdapter.onChatScroll = {
                if (bind.chatMessages.scrollState == RecyclerView.SCROLL_STATE_IDLE) {
                    if (chat_lines.isNotEmpty()) {
                        bind.chatMessages.scrollToPosition(chat_lines.size - 1)
                    }
                }
            }
            chatAdapter.onClick = { ClickChatj(isAndroidKeyboard()) }

            // ОТКЛЮЧАЕМ ПОЛЕ ВВОДА СМС И КНОПКИ
            bind.inputContainer.visibility = View.GONE

            bind.chatInput.apply {
                isEnabled = false
                isFocusable = false
                isFocusableInTouchMode = false
                isClickable = false
                showSoftInputOnFocus = false
            }

            bind.chatTypeBtn.apply {
                isEnabled = false
                isClickable = false
            }

            bind.historyNext.apply {
                isEnabled = false
                isClickable = false
            }

            bind.historyPrevious.apply {
                isEnabled = false
                isClickable = false
            }

            bind.sendMessageButton.apply {
                isEnabled = false
                isClickable = false
            }
            bind.chatInput.setOnEditorActionListener { _, _, _ -> true }
        }
        resolveAndApplyLocalPlayerId()
        startClock()
    }

    fun togglePassengerButton(show: Boolean) {
        activity.runOnUiThread {
            bind.passengerBtn.visibility = if (show) View.VISIBLE else View.GONE
        }
    }

    // ---------- ОТКРЫТИЕ ПЛАНШЕТА ИЗ HUD ----------

    private fun openTabletFromHud() {
        bind.hud.visibility = View.GONE

        setSpeedoVisible(false)
        Samp.getInstance().togglePlayer(0)

        ui.post {
            try {
                // теперь открываем главное меню планшета
                tabletMainUI.show()
                startTabletWatchFromHud()
            } catch (_: Throwable) {
            }
        }
    }

    private fun startTabletWatchFromHud() {
        if (tabletWatchRunning) return
        tabletWatchRunning = true

        ui.postDelayed(object : Runnable {
            override fun run() {
                // планшет считается открытым, пока виден ИЛИ главный экран, ИЛИ музыка
                val tabletVisible = try {
                    tabletMainUI.isVisible()
                } catch (_: Throwable) {
                    false
                } || GameTabletMusic.isVisible()

                if (!tabletVisible) {
                    // всё закрыто — возвращаем HUD
                    bind.hud.visibility = View.VISIBLE
                    setSpeedoVisible(true)
                    tabletWatchRunning = false

                    Samp.getInstance().togglePlayer(0)
                } else {
                    ui.postDelayed(this, 200)
                }
            }
        }, 200)
    }

    private fun resolveSpeedoView(): View? {
        if (speedoView != null) return speedoView
        speedoView = activity.findViewById(R.id.speedometer_main_layout)
        return speedoView
    }

    private fun setSpeedoVisible(visible: Boolean) {
        val v = resolveSpeedoView() ?: return
        if (visible) {
            v.visibility = if (prevSpeedoVisibility == View.INVISIBLE) View.INVISIBLE else View.VISIBLE
        } else {
            prevSpeedoVisibility = v.visibility
            v.visibility = View.GONE
        }
    }

    private fun startClock() {
        if (clockRunnable != null) return
        clockRunnable = object : Runnable {
            override fun run() {
                val nowStr = timeFmt.format(Date())
                bind.dateTime.text = nowStr
                clockHandler.postDelayed(this, 1000L)
            }
        }
        clockHandler.post(clockRunnable!!)
    }

    private fun stopClock() {
        clockRunnable?.let { clockHandler.removeCallbacks(it) }
        clockRunnable = null
    }

    private fun swapSmsNickId(text: String): String {
        return smsSwapRegex.replace(text) { m ->
            val keyword = m.groupValues[1]
            val nick = m.groupValues[2]
            val id = m.groupValues[3]
            "$keyword ($id) ($nick)"
        }
    }

    private fun resolveAndApplyLocalPlayerId() {
        fun tryGetIdOnce(): Int {
            try {
                val m = Samp::class.java.getMethod("getLocalPlayerId")
                val v = m.invoke(null) as? Int
                if (v != null && v >= 0) return v
            } catch (_: Throwable) {
            }
            try {
                val f = Samp::class.java.getField("LOCAL_PLAYER_ID")
                val v = f.getInt(null)
                if (v >= 0) return v
            } catch (_: Throwable) {
            }
            return -1
        }

        val id = tryGetIdOnce()
        if (id >= 0) {
            playerId = id
            activity.runOnUiThread { applyNicknameWithId() }
            return
        }
        val handler = Handler(Looper.getMainLooper())
        var attempts = 0
        val r = object : Runnable {
            override fun run() {
                val v = tryGetIdOnce()
                if (v >= 0) {
                    playerId = v
                    applyNicknameWithId()
                    return
                }
                if (++attempts < 10) handler.postDelayed(this, 500L)
            }
        }
        handler.post(r)
    }

    private fun applyNicknameWithId() {
        val nickname = readNickFromIni()
        val suffix = if (playerId >= 0) " ($playerId ID)" else ""
        bind.idAndNick.text = (nickname + suffix).uppercase()
    }

    private fun setHpAndArmor(hp: Int, armor: Int) {
        val hpClamped = hp.coerceIn(0, 100)
        val arClamped = armor.coerceIn(0, 100)

        if (hpClamped != lastHp) {
            val progress = hpClamped / 100f
            bind.radarHpProgress.progress = progress
            lastHp = hpClamped
        }

        if (arClamped != lastArmor) {
            val progress = arClamped / 100f
            bind.radarArmorProgress.progress = progress
            lastArmor = arClamped
        }
    }

    // Чтение ника из settings.ini
    private fun readNickFromIni(): String {
        try {
            val iniFile =
                File("/storage/emulated/0/Android/data/com.criminal.moscow/files/SAMP/settings.ini")
            if (iniFile.exists()) {
                val reader = BufferedReader(FileReader(iniFile))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    if (line!!.startsWith("name")) {
                        val parts = line!!.split("=")
                        if (parts.size == 2) {
                            reader.close()
                            return parts[1].trim()
                        }
                    }
                }
                reader.close()
            }
        } catch (_: Exception) {
        }
        return "Unknown"
    }

    fun UpdateHudInfo(
        health: Int,
        armour: Int,
        hunger: Int,
        weaponid: Int,
        ammo: Int,
        ammoclip: Int
    ) {
        activity.runOnUiThread {
            setHpAndArmor(health, armour)

            // Текущая иконка оружия
            val id = activity.resources.getIdentifier(
                String.format("weapon_%d", weaponid),
                "drawable",
                activity.packageName
            )
            if (id > 0) bind.radarWeapon.setImageResource(id)

            // Патроны — отображаем блок cartridges
            if ((weaponid > 15) && (weaponid < 44) && (weaponid != 21)) {
                Utils.ShowLayout(bind.radarCartridgesBg, true)
                Utils.ShowLayout(bind.radarCartridgesIc, true)
                Utils.ShowLayout(bind.radarCartridgesCount, true)

                val text =
                    String.format("%d <font color='#B0B0B0'>/ %d</font>", ammoclip, ammo - ammoclip)
                bind.radarCartridgesCount.text =
                    Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY)
            } else {
                bind.radarCartridgesBg.visibility = View.GONE
                bind.radarCartridgesIc.visibility = View.GONE
                bind.radarCartridgesCount.visibility = View.GONE
            }
        }
    }

    fun UpdateWanted(wantedLVL: Int) {
        activity.runOnUiThread {
            if (wantedLVL <= 0) {
                bind.stars.visibility = View.GONE
            } else {
                bind.stars.visibility = View.VISIBLE
                bind.stars.text = wantedLVL.toString()
            }
        }
    }

    fun toggleAll(toggle: Boolean, toggleChat: Boolean) {
        activity.runOnUiThread {
            bind.hud.visibility = if (toggle) View.VISIBLE else View.GONE
            bind.chatLayout.visibility = if (toggleChat) View.VISIBLE else View.GONE
        }
    }

    fun toggleGreenZone(toggle: Boolean) {
        activity.runOnUiThread {
            bind.greenZoneContainer.visibility = if (toggle) View.VISIBLE else View.GONE
        }
    }

    fun updateLevelInfo(level: Int, currentexp: Int, maxexp: Int) {
        activity.runOnUiThread {
            val strlevelinfo = String.format("%d/%d", currentexp, maxexp)
            // при необходимости можно вывести куда-нибудь на HUD
        }
    }

    // === Онлайн/hostname из скрипта ===
    private fun fetchAndUpdateOnlineOnce() {
        try {
            val req = Request.Builder().url(ONLINE_URL).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return
                val bodyString = resp.body?.string() ?: return
                val json = JSONObject(bodyString)

                val online = json.optInt("online", -1)
                val hostname = json.optString("hostname", "Unknown")

                activity.runOnUiThread {
                    // Когда добавишь TextView под онлайн/hostname — обновим их здесь.
                }
            }
        } catch (_: Exception) {
        }
    }

    fun startOnlinePolling(intervalSec: Long = 15) {
        if (onlineScheduler != null) return
        onlineScheduler = Executors.newSingleThreadScheduledExecutor().also { scheduler ->
            scheduler.scheduleAtFixedRate(
                { fetchAndUpdateOnlineOnce() },
                0, intervalSec, TimeUnit.SECONDS
            )
        }
    }

    fun stopOnlinePolling() {
        onlineScheduler?.shutdownNow()
        onlineScheduler = null
    }

    private fun ClickChatj(androidKeyboard: Boolean) {
        activity.runOnUiThread {
            // Поле ввода и кнопки отключены, работаем только с кастомной клавой
            if (isChatKeyboardVisible) {
                customKb.toggle(false)
                isChatKeyboardVisible = false
                Samp.ADMIN_RECON?.onKeyboardVisibilityChanged(false)
                val imm =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(bind.root.windowToken, 0)
            } else {
                customKb.toggle(true)
                isChatKeyboardVisible = true
                Samp.ADMIN_RECON?.onKeyboardVisibilityChanged(true)
                val imm =
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(bind.root.windowToken, 0)
            }
        }
    }

    fun updateMoney(money: Int) {
        activity.runOnUiThread {
            val formatter = DecimalFormat()
            val symbols = DecimalFormatSymbols.getInstance()
            symbols.groupingSeparator = '.'
            formatter.decimalFormatSymbols = symbols
            val s = formatter.format(money.toLong())
            bind.moneyCount.text = s
        }
    }

    fun ChangeChatFontSize(size: Int) {
        activity.runOnUiThread {
            chatFontSize = if (size == -1) defaultChatFontSize.toFloat() else size.toFloat()
            chatAdapter = ChatAdapter(activity, chatAdapter.items)
            bind.chatMessages.adapter = chatAdapter
            chatAdapter.onChatScroll = {
                if (bind.chatMessages.scrollState == RecyclerView.SCROLL_STATE_IDLE) {
                    if (chat_lines.isNotEmpty()) {
                        bind.chatMessages.scrollToPosition(chat_lines.size - 1)
                    }
                }
            }
            chatAdapter.onClick = { ClickChatj(isAndroidKeyboard()) }
            chatAdapter.notifyDataSetChanged()
        }
    }

    fun AddChatMessage(msg: String) {
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val fixed = swapSmsNickId(msg)
        chatAdapter.addItem(ChatMessage(time, fixed))
    }

    companion object {
        var chatFontSize: Float = 27f
        var defaultChatFontSize: Int = 27
    }

    fun AddToChatInput(msg: String?) {
        // Поле отключено, но если нужно — просто пробросим текст
        activity.runOnUiThread {
            bind.chatInput.setText(msg ?: "")
            val len: Int = bind.chatInput.text.length
            if (len >= 0) bind.chatInput.setSelection(len)
        }
    }

    fun ToggleChatInput(toggle: Boolean) {
        // Игнорируем, т.к. поле ввода выключено
        activity.runOnUiThread {
            bind.inputContainer.visibility = View.GONE
        }
    }

    override fun receivePacket(type: Int, data: String?) {
        // реализуй при необходимости
    }

    // --------------------- CHAT ADAPTER ---------------------
    data class ChatMessage(
        val time: String,
        val text: String
    )

    class ChatAdapter(
        context: Context?,
        private var chat_lines: MutableList<ChatMessage>
    ) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {

        private val inflater: LayoutInflater = LayoutInflater.from(context)

        var onClick: (() -> Unit)? = null
        var onChatScroll: (() -> Unit)? = null

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = inflater.inflate(R.layout.chatline, parent, false)
            view.setOnClickListener { onClick?.invoke() }
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val msg = chat_lines[position]
            holder.messageTime.text = msg.time
            val spanned = Html.fromHtml(msg.text, Html.FROM_HTML_MODE_LEGACY)
            holder.chatLineText.text = spanned
            holder.chatLineText.isSingleLine = false
            holder.chatLineText.ellipsize = null
            holder.chatLineText.setHorizontallyScrolling(false)
        }

        override fun getItemCount(): Int = chat_lines.size

        val items: MutableList<ChatMessage>
            get() = chat_lines

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val messageTime: TextView = view.findViewById(R.id.message_time)
            val chatLineText: TextView = view.findViewById(R.id.chat_line_text)
        }

        fun addItem(item: ChatMessage) {
            activity.runOnUiThread {
                if (chat_lines.size > 70) {
                    chat_lines.removeAt(0)
                    notifyItemRemoved(0)
                }
                chat_lines.add(item)
                notifyItemInserted(chat_lines.size - 1)
                onChatScroll?.invoke()
            }
        }
    }
}
