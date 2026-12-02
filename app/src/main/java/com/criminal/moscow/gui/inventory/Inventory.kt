package com.criminal.moscow.gui.inventory

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.DragEvent
import android.view.View
import android.view.View.OnDragListener
import android.view.ViewGroup
import android.view.ViewParent
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.criminal.launcher.utils.JsonUtilKt
import com.criminal.moscow.R
import com.criminal.moscow.SnapShot.Companion.SNAP_OBJ
import com.criminal.moscow.SnapShot.Companion.SNAP_PED
import com.criminal.moscow.SnapShot.Companion.SNAP_PED_PLAYER
import com.criminal.moscow.SnapShot.Companion.SNAP_TEXTURE
import com.criminal.moscow.SnapShot.Companion.nativeEntitySnapAddToQueue
import com.criminal.moscow.core.Samp.activity
import com.criminal.moscow.databinding.InventoryBinding
import com.criminal.moscow.databinding.InventoryItemBinding
import com.criminal.moscow.databinding.InventoryQuickMenuBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.inventory.adapter.InventoryItemAdapter
import com.criminal.moscow.gui.inventory.data.InventoryAction
import com.criminal.moscow.gui.inventory.data.InventoryCharacterInfo
import com.criminal.moscow.gui.inventory.data.InventoryItemType
import com.criminal.moscow.gui.inventory.data.InventoryItemUpdate
import com.criminal.moscow.gui.inventory.data.InventoryResultItem
import com.criminal.moscow.gui.inventory.data.InventoryServerInfo
import com.criminal.moscow.gui.inventory.data.InventoryType
import com.criminal.moscow.gui.inventory.data.InventoryZoneInfo
import com.criminal.moscow.gui.inventory.service.MoveItemServiceImpl
import com.criminal.moscow.gui.inventory.utils.InventoryUtilsKt.setAllConstraintLayoutsBackground
import com.criminal.moscow.gui.inventory.utils.InventoryUtilsKt.setAllTextViewsVisible
import com.criminal.moscow.gui.inventory.utils.InventoryUtilsKt.setTranslationWithOffset
import com.criminal.moscow.gui.util.EasyAnimation.Companion.INSTANCE
import com.criminal.moscow.gui.util.GridItemDecoration
import eightbitlab.com.blurview.RenderScriptBlur
import org.json.JSONObject
import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.Reflection
import kotlin.text.Typography.rightDoubleQuote


class Inventory : NativeGui<InventoryBinding>(Reflection.getOrCreateKotlinClass(InventoryBinding::class.java), false, false, true, true) {
    private val accessoryAdapter: InventoryItemAdapter = InventoryItemAdapter()
    private external fun switchToggle(toggle: Boolean)


    val bind = getBinding() as InventoryBinding
    private val fadeIn: Animation = AnimationUtils.loadAnimation(activity, R.anim.animation_expand_fade_in)
    private val fadeOut: Animation = AnimationUtils.loadAnimation(activity, R.anim.animation_expand_fade_out)
    var decorView: View = activity.window.decorView
    var windowBackground: Drawable = decorView.background

    val inventoryAdapter: InventoryItemAdapter = InventoryItemAdapter()

    var isQuickMenuInitialized: Boolean = false
    private val moveItemService = MoveItemServiceImpl()

    private val quickMenu: View? = null
    private val quickMenuBinding: InventoryQuickMenuBinding = InventoryQuickMenuBinding.bind(activity.layoutInflater.inflate(R.layout.inventory_quick_menu, null))

    private val gridItemDecoration: GridItemDecoration = GridItemDecoration(0.1728f, 0.2278f, 0.012f, 0.012f, 0.05f)
    private val gridItemDecorationAcs: GridItemDecoration = GridItemDecoration(0.4128f, 0.2258f, 0.012f, 0.012f, 0.05f)

    init {
        activity.runOnUiThread {
            bind.invList.addItemDecoration(gridItemDecoration)
            bind.accessoryList.addItemDecoration(gridItemDecorationAcs)

            val dragListener = object : OnDragListener {
                override fun onDrag(view: View, dragEvent: DragEvent): Boolean {
                    var inventoryItemAdapter: InventoryItemAdapter
                    var inventoryItemAdapter2: InventoryItemAdapter

                    when (dragEvent.action) {
                        1 -> {
                            val localState: Any = dragEvent.localState
                            Intrinsics.checkNotNull(
                                localState,
                                "null cannot be cast to non-null type android.view.View"
                            )
                            setAllConstraintLayoutsBackground(
                                ((localState as View) as ViewGroup)!!,
                                R.drawable.inv_item_def_bg
                            )
                            return dragEvent.clipDescription.hasMimeType("text/plain")
                        }

                        2 -> {
                            val localState2: Any = dragEvent.localState
                            Intrinsics.checkNotNull(
                                localState2,
                                "null cannot be cast to non-null type android.view.View"
                            )
                            setAllTextViewsVisible(localState2 as View)
                            view.invalidate()
                        }

                        3 -> {
                            if (dragEvent.localState == null) {
                                return false
                            }
                            val localState3: Any = dragEvent.localState
                            Intrinsics.checkNotNull(
                                localState3,
                                "null cannot be cast to non-null type android.view.View"
                            )
                            val view2 = localState3 as View
                            setAllTextViewsVisible(view2)
                            if (view.tag != null && view2.tag != null) {
                                val tag: Any = view.tag
                                Intrinsics.checkNotNull(
                                    tag,
                                    "null cannot be cast to non-null type com.russia.game.gui.inventory.data.InventoryZoneInfo"
                                )
                                val inventoryZoneInfo = tag as InventoryZoneInfo
                                val tag2 = view2.tag
                                Intrinsics.checkNotNull(
                                    tag2,
                                    "null cannot be cast to non-null type com.russia.game.gui.inventory.data.InventoryZoneInfo"
                                )
                                val inventoryZoneInfo2 = tag2 as InventoryZoneInfo

                                inventoryItemAdapter = when(inventoryZoneInfo2.inventoryType.ordinal) {
                                    0 -> accessoryAdapter
                                    1 -> inventoryAdapter
                                    else -> return false

                                }

                                inventoryItemAdapter2 = when(inventoryZoneInfo.inventoryType.ordinal) {
                                    0 -> accessoryAdapter
                                    1 -> inventoryAdapter
                                    else -> return false
                                }
                                val moveItemServiceImpl: MoveItemServiceImpl = moveItemService
                                val currentList: MutableList<InventoryResultItem> = inventoryItemAdapter.currentList

                                val currentList2: MutableList<InventoryResultItem> = inventoryItemAdapter2.currentList

                                moveItemServiceImpl.moveItem(
                                    inventoryZoneInfo2,
                                    inventoryZoneInfo,
                                    currentList,
                                    currentList2
                                )
                                inventoryItemAdapter.notifyDataSetChanged()
                                inventoryItemAdapter2.notifyDataSetChanged()
                                view2.invalidate()
                                view.invalidate()
                                return true
                            } else {
                                return false
                            }
                        }

                        4 -> view.invalidate()
                        5 -> view.invalidate()
                        6 -> view.invalidate()
                        else -> return false
                    }
                    return true
                }

            }
            inventoryAdapter.onItemDropped = { inventoryItemAdapter: InventoryItemAdapter?, inventoryItemBinding: InventoryItemBinding?, i: Int? ->
                inventoryItemBinding?.invItem?.setOnClickListener {
                    val parent: ViewParent = it.parent
                    setAllConstraintLayoutsBackground(
                        (parent as ViewGroup),
                        R.drawable.inv_item_def_bg
                    )
                    if ((inventoryItemAdapter!!.currentList[i!!] as InventoryResultItem).id == 0) {
                        removeQuickMenuNearItem()
                        return@setOnClickListener
                    }
                    it.setBackgroundResource(R.drawable.inventory_quick_btn_active_bg)
                    addQuickMenuNearItem(inventoryItemBinding, inventoryItemAdapter, i)
                }
                inventoryItemBinding?.invItem?.setOnDragListener(dragListener)

            }
            accessoryAdapter.onItemDropped = { inventoryItemAdapter: InventoryItemAdapter?, inventoryItemBinding: InventoryItemBinding?, i: Int? ->
                inventoryItemBinding?.invItem?.setOnDragListener(dragListener)
            }
            inventoryAdapter.inventoryType = InventoryType.INVENTORY
            bind.invList.adapter = inventoryAdapter
            accessoryAdapter.inventoryType = InventoryType.ACCESSORY
            bind.accessoryList.adapter = accessoryAdapter

            INSTANCE.setOnClickListenerWithAnim(bind.exitBtn) {
                closeInventoryLocal()
            }
        }
    }
    private fun closeInventoryLocal() {
        if (isQuickMenuInitialized) {
            removeQuickMenuNearItem()
        }
        if (bind.invPopUpBlur.visibility == View.VISIBLE) {
            bind.invPopUpBlur.visibility = View.GONE
        }
        try {
            switchToggle(false)
        } catch (e: UnsatisfiedLinkError) {
            e.printStackTrace()
        }
        destroy()
    }




    fun addQuickMenuNearItem(inventoryItemBinding: InventoryItemBinding,  inventoryItemAdapter: InventoryItemAdapter, i: Int) {

        val inventoryBinding = getBinding() as InventoryBinding
        if ((inventoryItemAdapter.currentList[i] as InventoryResultItem).id != 0) {
            addQuickMenuNearItem()
            quickMenuBinding.blurView.setupWith(this.rootView, RenderScriptBlur(activity))
                .setFrameClearDrawable(
                    this.windowBackground
                ).setBlurRadius(3.0f)
            val inventoryResultItem = inventoryItemAdapter.currentList[i] as InventoryResultItem
            val inventoryQuickMenuBinding = this.quickMenuBinding
            inventoryQuickMenuBinding.itemTitle.text = inventoryResultItem.title
            val id = inventoryResultItem.id
            if (207 > id || id >= 210) {
                inventoryQuickMenuBinding.itemDescription.text = inventoryResultItem.description
            } else {
                try {
                    val property = inventoryResultItem.property
                    if (property != null) {
                        val parseLong = property.toLong()
                        val textView = inventoryQuickMenuBinding.itemDescription
                        val format = String.format(
                            inventoryResultItem.description,
                            *arrayOf<Any>(convertSecondsToReadableTime(parseLong)).copyOf(1)
                        )
                        Intrinsics.checkNotNullExpressionValue(format, "format(...)")
                        textView.text = format
                    }
                } catch (unused: NumberFormatException) {
                    inventoryQuickMenuBinding.itemDescription.text = "Ошибка!"
                }
            }
            println("item type $inventoryResultItem.typeId")
            when(inventoryResultItem.typeId) {
                InventoryItemType.SKIN.id -> {
                    nativeEntitySnapAddToQueue(
                        0,
                        inventoryQuickMenuBinding.itemImg,
                        SNAP_PED,
                        inventoryResultItem.gameId,
                        0,
                        0,
                        0.82f,
                        10.0f,
                        180.0f,
                        30.0f
                    )
                }
                InventoryItemType.ACCESSORY.id ->  nativeEntitySnapAddToQueue(
                    0,
                    inventoryQuickMenuBinding.itemImg,
                    SNAP_OBJ,
                    inventoryResultItem.gameId,0, 0, 0.7f, 0.0f, 180.0f, 90.0f, 0.0f, 0.5f, -1.0f)

                else -> {
                    nativeEntitySnapAddToQueue(
                        0,
                        inventoryQuickMenuBinding.itemImg,
                        SNAP_TEXTURE,
                        inventoryResultItem.gameId,0, 0, 0.7f, 0.0f, 180.0f, 90.0f, 0.0f, 0.5f, -1.0f)
                }
            }

            INSTANCE.setOnClickListenerWithAnim(inventoryQuickMenuBinding.itemActionUse) {
                val popUpType = PopUpType.USE
                openPopUpWindow(popUpType, inventoryResultItem)
                val parent: ViewParent = inventoryItemBinding.invItem.parent
                setAllConstraintLayoutsBackground(
                    parent as ViewGroup,
                    R.drawable.inv_item_def_bg
                )
            }

            INSTANCE.setOnClickListenerWithAnim(inventoryQuickMenuBinding.itemActionTrade) {

            }
            INSTANCE.setOnClickListenerWithAnim(inventoryQuickMenuBinding.itemActionDrop) {
                val popUpType = PopUpType.DROP
                openPopUpWindow(popUpType, inventoryResultItem)
                val parent: ViewParent = inventoryItemBinding.invItem.parent
                setAllConstraintLayoutsBackground(
                    parent as ViewGroup,
                    R.drawable.inv_item_def_bg
                )
            }

            INSTANCE.setOnClickListenerWithAnim(inventoryQuickMenuBinding.itemActionSplit) {
                val popUpType = PopUpType.SPLIT
                openPopUpWindow(popUpType, inventoryResultItem)
                val parent: ViewParent = inventoryItemBinding.invItem.parent
                setAllConstraintLayoutsBackground(
                    parent as ViewGroup,
                    R.drawable.inv_item_def_bg
                )
            }
            quickMenuBinding.root.post {

                if (!inventoryItemAdapter.isPenultimateInRow(i, bind.invList.layoutManager as GridLayoutManager)) {
                    val layoutManager2 = inventoryBinding.invList.layoutManager
                    Intrinsics.checkNotNull(
                        layoutManager2,
                        "null cannot be cast to non-null type androidx.recyclerview.widget.GridLayoutManager"
                    )
                    if (!inventoryItemAdapter.isLastInRow(i, layoutManager2 as GridLayoutManager)) {

                        val constraintLayout: ConstraintLayout = inventoryItemBinding.invItem
                        val constraintLayout2 = quickMenuBinding.inventoryQuickMenu
                        val i2: Int = R.dimen._4sdp
                        Intrinsics.checkNotNull(constraintLayout2)
                        Intrinsics.checkNotNull(constraintLayout)
                        setTranslationWithOffset(
                            activity,
                            constraintLayout2,
                            constraintLayout,
                            i2,
                            false
                        )
                        return@post
                    }
                }

                val constraintLayout3: ConstraintLayout = inventoryItemBinding.invItem
                val constraintLayout4 = quickMenuBinding.inventoryQuickMenu
                val i3: Int = R.dimen._4sdp
                Intrinsics.checkNotNull(constraintLayout4)
                Intrinsics.checkNotNull(constraintLayout3)
                setTranslationWithOffset(activity, constraintLayout4, constraintLayout3, i3, true)
            }
        }
    }



    private fun addQuickMenuNearItem() {
        if (!this.isQuickMenuInitialized) {
            (getBinding() as InventoryBinding).inventory.addView(quickMenuBinding.inventoryQuickMenu)
            this.isQuickMenuInitialized = true
        }
    }

    fun removeQuickMenuNearItem() {
        val constraintLayout = (getBinding() as InventoryBinding).inventory
        if (quickMenuBinding.inventoryQuickMenu.parent != null) {
            constraintLayout.removeView(quickMenuBinding.inventoryQuickMenu)
            this.isQuickMenuInitialized = false
        }
    }

    fun openPopUpWindow(popUpType: PopUpType, inventoryResultItem: InventoryResultItem) {

        if (inventoryResultItem.id != 0) {
            if (this.isQuickMenuInitialized) {
                removeQuickMenuNearItem()
            }

            bind.invPopUpBlur.setupWith(this.rootView, RenderScriptBlur(activity))
                .setFrameClearDrawable(
                    windowBackground
                ).setBlurRadius(3.0f)

            INSTANCE.ShowLayout(bind.invPopUpBlur)
            bind.invPopUpBlur.setOnClickListener {
                INSTANCE.HideLayout(bind.invPopUpBlur) {
                    bind.invPopUpBlur.visibility = View.GONE
                }
            }
            bind.popUpItemCount.text = inventoryResultItem.count.toString() + " шт."
            bind.popUpItemName.text = inventoryResultItem.title
            println("item type $inventoryResultItem.typeId")

            when(inventoryResultItem.typeId) {
                InventoryItemType.SKIN.id -> {
                    nativeEntitySnapAddToQueue(
                        0,
                        bind.popUpItemImg,
                        SNAP_PED,
                        inventoryResultItem.gameId,
                        0,
                        0,
                        0.82f,
                        10.0f,
                        180.0f,
                        30.0f
                    )
                }
                InventoryItemType.ACCESSORY.id -> {
                    nativeEntitySnapAddToQueue(
                        0,
                        bind.popUpItemImg,
                        SNAP_OBJ,
                        inventoryResultItem.gameId,0, 0, 0.7f, 0.0f, 180.0f, 90.0f, 0.0f, 0.5f, -1.0f)
                }
                else -> {
                    nativeEntitySnapAddToQueue(
                        0,
                        bind.popUpItemImg,
                        SNAP_TEXTURE,
                        inventoryResultItem.gameId,0, 0, 0.7f, 0.0f, 180.0f, 90.0f, 0.0f, 0.5f, -1.0f)
                }
            }

            bind.itemCountRedSeekBar.visibility = View.GONE
            bind.itemCountYellowSeekBar.visibility = View.INVISIBLE
            var text = ""
            when (popUpType.typeId) {
                PopUpType.USE.ordinal -> {
                    println("popUp type " + popUpType.typeId.toInt())
                    text = "использовать"
                    bind.popUpTitle.text = "Использование предметов"
                    bind.itemCountYellowSeekBar.visibility = View.VISIBLE
                    bind.popUpAcceptTextBtn.text = "использовать"
                    bind.popUpAcceptBtn.setBackgroundResource(R.drawable.inv_pop_up_yellow_btn_bg)
                    bind.itemCount.text = "1/" + inventoryResultItem.count
                    bind.itemCountYellowSeekBar.progress = 1
                    bind.itemCountYellowSeekBar.setMax(inventoryResultItem.count)
                    bind.itemCountYellowSeekBar.setMin(1)
                    bind.itemCountYellowSeekBar.setOnSeekBarChangeListener(object :
                        OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar, i: Int, b: Boolean) {
                            val sb = StringBuilder()
                            sb.append(i)
                            sb.append('/')
                            sb.append(inventoryResultItem.count)
                            bind.itemCount.text = sb.toString()
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar) {
                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar) {
                        }
                    })
                    INSTANCE.setOnClickListenerWithAnim(bind.popUpAcceptBtn) {
                        INSTANCE.HideLayout(bind.invPopUpBlur) {
                            bind.invPopUpBlur.visibility = View.GONE
                        }
                        onSendDataServer(JsonUtilKt.toStringJson(InventoryAction(inventoryAdapter.currentList.indexOf(inventoryResultItem), bind.itemCountYellowSeekBar.progress, InventoryType.INVENTORY.typeId, PopUpType.USE.typeId)))
                    }
                }

                PopUpType.TRADE.ordinal -> {
                    println("popUp type " + popUpType.typeId.toInt())
                    println("передача")
                }

                PopUpType.SPLIT.ordinal -> {
                    println("popUp type " + popUpType.typeId.toInt())
                    text = "разделить"
                    bind.popUpTitle.text = "Разделение предметов"
                    bind.itemCountYellowSeekBar.visibility = View.VISIBLE
                    bind.popUpAcceptTextBtn.text = "разделить"
                    bind.popUpAcceptBtn.setBackgroundResource(R.drawable.inv_pop_up_yellow_btn_bg)
                    bind.itemCount.text = "1/" + inventoryResultItem.count
                    bind.itemCountYellowSeekBar.progress = 1
                    bind.itemCountYellowSeekBar.setMax(inventoryResultItem.count)
                    bind.itemCountYellowSeekBar.setMin(1)
                    bind.itemCountYellowSeekBar.setOnSeekBarChangeListener(object :
                        OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar, i: Int, b: Boolean) {
                            val sb = StringBuilder()
                            sb.append(i)
                            sb.append('/')
                            sb.append(inventoryResultItem.count)
                            bind.itemCount.text = sb.toString()
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar) {
                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar) {
                        }
                    })
                    INSTANCE.setOnClickListenerWithAnim(bind.popUpAcceptBtn) {
                        INSTANCE.HideLayout(bind.invPopUpBlur) {
                            bind.invPopUpBlur.visibility = View.GONE
                        }
                        if (bind.itemCountYellowSeekBar.progress < inventoryResultItem.count) {
                            val currentList: List<InventoryResultItem> = inventoryAdapter.currentList

                            println(JsonUtilKt.toStringJson(currentList))
                            val it: Iterator<InventoryResultItem> = currentList.iterator()
                            var i = 0
                            while (true) {
                                if (!it.hasNext()) {
                                    i = -1
                                    break
                                }
                                val inventoryResultItem = it.next() as InventoryResultItem
                                if (inventoryResultItem.id == 0 && inventoryResultItem.count == 0) {
                                    break
                                }
                                i++
                            }
                            if (i == -1) {
                                //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Нет свободных слотов для разделения!", NoticeType.ERROR, 0, 4, null as Any? )
                                return@setOnClickListenerWithAnim
                            }
                            val obj: Any = currentList[i]
                            val inventoryResultItem3 = obj as InventoryResultItem
                            inventoryResultItem3.id = inventoryResultItem.id
                            inventoryResultItem3.title = inventoryResultItem.title
                            inventoryResultItem3.description = inventoryResultItem.description
                            inventoryResultItem3.gameId = inventoryResultItem.gameId
                            inventoryResultItem3.droppable = inventoryResultItem.droppable
                            inventoryResultItem3.count = bind.itemCountYellowSeekBar.progress
                            inventoryResultItem3.typeId = inventoryResultItem.typeId
                            val obj2: Any = currentList[currentList.indexOf(inventoryResultItem)]

                            val inventoryResultItem5 = obj2 as InventoryResultItem
                            inventoryResultItem5.id = inventoryResultItem.id
                            inventoryResultItem5.title = inventoryResultItem.title
                            inventoryResultItem5.description = inventoryResultItem.description
                            inventoryResultItem5.gameId = inventoryResultItem.gameId
                            inventoryResultItem5.droppable = inventoryResultItem.droppable
                            inventoryResultItem5.count = inventoryResultItem.count - bind.itemCountYellowSeekBar.progress
                            inventoryResultItem5.typeId = inventoryResultItem.typeId
                            inventoryAdapter.notifyDataSetChanged()
                            onSendDataServer(
                                JsonUtilKt.toStringJson(InventoryAction(inventoryAdapter.currentList.indexOf(inventoryResultItem), bind.itemCountYellowSeekBar.progress, InventoryType.INVENTORY.typeId, PopUpType.SPLIT.typeId)))
                        }
                    }
                }

                PopUpType.DROP.ordinal -> {
                    println("popUp type " + popUpType.typeId.toInt())
                    text = "выкинуть"
                    bind.popUpTitle.text = "Выкинуть премдет"
                    bind.itemCountRedSeekBar.visibility = View.VISIBLE
                    bind.popUpAcceptTextBtn.text = "выкинуть"
                    bind.popUpAcceptBtn.setBackgroundResource(R.drawable.inv_pop_up_red_btn_bg)
                    bind.itemCount.text = "1/" + inventoryResultItem.count
                    bind.itemCountRedSeekBar.progress = 1
                    bind.itemCountRedSeekBar.setMax(inventoryResultItem.count)
                    bind.itemCountRedSeekBar.setMin(1)
                    bind.itemCountRedSeekBar.setOnSeekBarChangeListener(object :
                        OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: SeekBar, i: Int, b: Boolean) {
                            val sb = StringBuilder()
                            sb.append(i)
                            sb.append('/')
                            sb.append(inventoryResultItem.count)
                            bind.itemCount.text = sb.toString()
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar) {
                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar) {
                        }
                    })
                    INSTANCE.setOnClickListenerWithAnim(bind.popUpAcceptBtn) {
                        INSTANCE.HideLayout(bind.invPopUpBlur) {
                            bind.invPopUpBlur.visibility = View.GONE
                        }
                        onSendDataServer(
                            JsonUtilKt.toStringJson(InventoryAction(inventoryAdapter.currentList.indexOf(inventoryResultItem),
                                    bind.itemCountRedSeekBar.progress,
                                    InventoryType.INVENTORY.typeId,
                                    PopUpType.DROP.typeId
                                )
                            ))
                    }
                }
            }

            INSTANCE.setOnClickListenerWithAnim(bind.popUpDeclineBtn) {
                INSTANCE.HideLayout(bind.invPopUpBlur) {
                    bind.invPopUpBlur.visibility = View.GONE
                }
            }
            bind.popUpDescription.text = createColoredSpannable(
                """
                Укажите количество предмета
                “${inventoryResultItem.title}” которое Вы хотите $text
                """.trimIndent(),
                "“" + inventoryResultItem.title + rightDoubleQuote,
                "#FCE391",
                "#FFFFFF"
            )
        }
    }

    private fun createColoredSpannable(
        str: String,
        str2: String,
        str3: String,
        str4: String
    ): SpannableString {

        val spannableString = SpannableString(str)
        println("color start " + str.indexOf(str3))
        val length = str2.length + str.indexOf(str3)
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor(str3)),
            str.indexOf(str3) + 1,
            length,
            33
        )
        spannableString.setSpan(
            ForegroundColorSpan(Color.parseColor(str4)),
            0,
            str.indexOf(str3) + 1,
            33
        )
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor(str4)), length, str.length, 33)
        return spannableString
    }

    private fun update(str: String, str2: String?) {
        val inventoryResultItem: InventoryResultItem
        var currentList: MutableList<InventoryResultItem>? = null
        val inventoryItemUpdate = JsonUtilKt.toModel(str2, InventoryItemUpdate::class.java)
        inventoryResultItem = if (inventoryItemUpdate.id == 0 && inventoryItemUpdate.count == 0) {
            moveItemService.emptyInventoryItem()
        } else {
            InventoryResultItem(
                inventoryItemUpdate.count,
                inventoryItemUpdate.description,
                inventoryItemUpdate.droppable,
                inventoryItemUpdate.id,
                inventoryItemUpdate.gameId,
                inventoryItemUpdate.property,
                inventoryItemUpdate.title,
                inventoryItemUpdate.typeId
            )
        }
        val inventoryItemAdapter: InventoryItemAdapter? =
            if (Intrinsics.areEqual(str as Any, "inventory" as Any)) {
                inventoryAdapter
            } else if (Intrinsics.areEqual(str as Any, "accessory" as Any)) {
                accessoryAdapter
            } else {
                //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Инвентарь не найден! Попробуйте повторить попытку.", NoticeType.ERROR, 0, 4, null as Any?)
                return
            }
        println("update type $str")
        if (inventoryItemAdapter != null) {
            currentList = inventoryItemAdapter.currentList
        }
        if (inventoryItemAdapter == null) {
            //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Слоты инвентаря не загружены! Попробуйте повторить попытку.", NoticeType.ERROR, 0, 4, null as Any?)
        } else if (currentList != null) {
            if (currentList.isEmpty()) {
                //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Слоты инвентаря не загружены! Попробуйте повторить попытку.", NoticeType.ERROR, 0, 4, null as Any?)
            } else {
                println("update slot " + inventoryItemUpdate.slotId)
                println("Before: " + currentList[inventoryItemUpdate.slotId])
                val inventoryResultItem2 =
                    currentList[inventoryItemUpdate.slotId]
                inventoryResultItem2.id = inventoryResultItem.id
                inventoryResultItem2.title = inventoryResultItem.title
                inventoryResultItem2.description = inventoryResultItem.description
                inventoryResultItem2.gameId = inventoryResultItem.gameId
                inventoryResultItem2.droppable = inventoryResultItem.droppable
                inventoryResultItem2.count = inventoryResultItem.count
                inventoryResultItem2.typeId = inventoryResultItem.typeId
                println("After: " + currentList[inventoryItemUpdate.slotId])
                inventoryItemAdapter.notifyDataSetChanged()
            }
        }
    }

    private fun load(str: String, str2: String?) {
        val mergeItems = mergeItems(JsonUtilKt.toListModel(str2, InventoryServerInfo::class.java))
        println(mergeItems.size)
        if (Intrinsics.areEqual(str as Any, "inventory" as Any)) {
            inventoryAdapter.submitList(mergeItems)
        } else if ((Intrinsics.areEqual(str as Any, "accessory" as Any))) {
            accessoryAdapter.submitList(mergeItems)
        }

    }

    private fun mergeItems(inventoryServerInfo: MutableList<InventoryServerInfo>?): MutableList<InventoryResultItem> {
        var inventoryResultItem: InventoryResultItem
        val arrayList: ArrayList<InventoryResultItem> = ArrayList(25)
        for (i in 0..24) {
            inventoryResultItem = if (inventoryServerInfo != null) {
                InventoryResultItem(
                    inventoryServerInfo[i].count,
                    inventoryServerInfo[i].description,
                    inventoryServerInfo[i].droppable,
                    inventoryServerInfo[i].id,
                    inventoryServerInfo[i].gameId,
                    inventoryServerInfo[i].property,
                    inventoryServerInfo[i].title,
                    inventoryServerInfo[i].typeId
                )
            } else {
                emptyInventoryItem()
            }
            if (inventoryResultItem != null) {
                arrayList.add(inventoryResultItem)
            }

            //inventoryResultItem = emptyInventoryItem()
            //arrayList.add(inventoryResultItem)
        }
        return arrayList
    }

    private fun emptyInventoryItem(): InventoryResultItem {
        return InventoryResultItem(0, "", false, 0, 0, "","",0)
    }

    private fun updateCharacterInfo(str: String?) {
        val inventoryCharacterInfo = JsonUtilKt.toModel(str, InventoryCharacterInfo::class.java)

        bind.satietyText.text = """
            Сытость
            ${inventoryCharacterInfo.satiety}%
            """.trimIndent()

        val `split$default`: List<*> = inventoryCharacterInfo.nickname.split("_");



        bind.charNick.text =
            """${`split$default`[0] as String} ${`split$default`[1] as String}
ИМЯ ПЕРСОНАЖА"""
        val sb = StringBuilder("Игровой уровень\n")
        sb.append(inventoryCharacterInfo.level)
        sb.append(" уровень")
        bind.charLvl.text = sb.toString()

        nativeEntitySnapAddToQueue(0, bind.charSkin, SNAP_PED_PLAYER, inventoryCharacterInfo.skinId, 0, 0, 0.82f, 10.0f, 180.0f, 30.0f)
    }

    private fun convertSecondsToReadableTime(j: Long): String {
        return if (j >= 86400) {
            (j / (86400L)).toString() + " дн."
        } else if (j >= 3600) {
            (j / (3600L)).toString() + " ч."
        } else if (j >= 60) {
            (j / (60L)).toString() + " мин."
        } else {
            "$j сек."
        }
    }


    override fun destroy() {
        removeQuickMenuNearItem()
        super.destroy()
    }

    override fun receivePacket(rpcid: Int, data: String?) {
        when(rpcid){
            InventoryResponse.LOAD_INVENTORY.actionId -> load("inventory", data)
            InventoryResponse.LOAD_ACCESSORY.actionId -> load("accessory", data)
            InventoryResponse.UPDATE_CHARACTER_INFO.actionId -> updateCharacterInfo(data)
            InventoryResponse.UPDATE_INVENTORY.actionId -> update("inventory", data)
            InventoryResponse.UPDATE_ACCESSORY.actionId -> update("accessory", data)
        }
    }
    companion object {
        enum class InventoryResponse(val actionId: Int) {
            LOAD_INVENTORY(0),
            LOAD_ACCESSORY(1),
            UPDATE_CHARACTER_INFO(2),
            UPDATE_INVENTORY(3),
            UPDATE_ACCESSORY(4);



        }
        enum class PopUpType(val typeId: Int) {
            USE(0),
            TRADE(1),
            DROP(2),
            SPLIT(3);


        }
    }
}