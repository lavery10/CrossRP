package com.criminal.moscow.gui.tuning

import android.view.View
import com.criminal.launcher.utils.JsonUtilKt
import com.criminal.moscow.databinding.TuningLayoutBinding
import com.criminal.moscow.gui.NativeGui
import com.criminal.moscow.gui.util.EasyAnimation

import com.skydoves.colorpickerview.ColorEnvelope
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

import kotlin.jvm.internal.Intrinsics
import kotlin.jvm.internal.Reflection


class Tuning : NativeGui<TuningLayoutBinding>(Reflection.getOrCreateKotlinClass(TuningLayoutBinding::class.java), false, false, true, true) {
    var buyValue: Int = 0
    var currentWheel = 0
    private val dec: DecimalFormat = DecimalFormat("###,###,###,###,###", DecimalFormatSymbols(Locale.ENGLISH))
    val defaultCarSettingsMap: MutableMap<Int, Int> = LinkedHashMap()
    val priceMap: MutableMap<Int, Int> = LinkedHashMap()

    private val menuAdapter: TuningMenuAdapter = TuningMenuAdapter()
    private val neonTypeAdapter: TuningAdapter = TuningAdapter()
    private val nitroAdapter: TuningAdapter = TuningAdapter()
    private val stroboscopeAdapter: TuningAdapter = TuningAdapter()
    private val vinylAdapter: VinylAdapter = VinylAdapter()
    val tuningLayoutBinding = getBinding() as TuningLayoutBinding

    var currentState: CurrentState = CurrentState.START_STATE


    external fun nativeChangeValue(type: Int, value: Int)

    private external fun nativeGetCurrentValue(type: Int): Int

    private external fun nativeIsAvailable(type: Int): Boolean

    external fun turnOnLights()
    init {

        tuningLayoutBinding.tuningMenuRc.setAdapter(menuAdapter)
        tuningLayoutBinding.neonTypeRc.setAdapter(neonTypeAdapter)
        tuningLayoutBinding.stroboscopeRc.setAdapter(stroboscopeAdapter)
        tuningLayoutBinding.nitroRc.setAdapter(nitroAdapter)
        tuningLayoutBinding.vinylsMenuRc.setAdapter(vinylAdapter)
        tuningLayoutBinding.vinylsMenuRc.setHasFixedSize(true)
        tuningLayoutBinding.vinylsMenuRc.setItemViewCacheSize(23)
        tuningLayoutBinding.vinylsMenuRc.visibility = View.GONE

        menuAdapter.menuClickListener = object : TuningMenuAdapter.OnMenuClickListener {
            override fun onMenuClickListener(tuningMenuType: TuningMenuType?) {
                when (tuningMenuType?.ordinal) {
                    0 -> {
                        currentState = CurrentState.NEON_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.chooseColorContainer.visibility = 8
                        tuningLayoutBinding.chooseStroboscopeContainer.visibility = 8
                        tuningLayoutBinding.chooseNitroContainer.visibility = 8
                        tuningLayoutBinding.vinylsMenuRc.visibility = 8
                        tuningLayoutBinding.chooseNeonTypeContainer.visibility = 0
                        return
                    }

                    1 -> {
                        currentState = CurrentState.COLOR_NEON_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.typeOfCurrentColor.text = "Цвет неона"
                        setProductPrice("Цвет неона", 0)
                        showColorSettings(tuningMenuType, false, false)
                        return
                    }

                    2 -> {
                        turnOnLights()
                        currentState = CurrentState.HEADLIGHTS_COLOR_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.typeOfCurrentColor.setText("Цвет фар")
                        setProductPrice("Цвет фар", 0)
                        showColorSettings(tuningMenuType, false, false)
                        return
                    }

                    3 -> {
                        currentState = CurrentState.TINTING_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.typeOfCurrentColor.setText("Цвет тонировки")
                        setProductPrice("Цвет тонировки", 0)
                        showColorSettings(tuningMenuType, true, true)
                        return
                    }

                    4 -> {
                        currentState = CurrentState.BODY_PAINTING_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.typeOfCurrentColor.text = "Цвет кузова"
                        setProductPrice("Цвет кузова", 0)
                        showColorSettings(tuningMenuType, false, true)
                        return
                    }

                    5 -> {
                        currentState = CurrentState.WHEELS_PAINTING_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.typeOfCurrentColor.setText("Цвет дисков")
                        setProductPrice("Цвет дисков", 0)
                        showColorSettings(tuningMenuType, false, true)
                        return
                    }

                    7 -> {
                        turnOnLights();
                        currentState = CurrentState.STROBOSCOPES_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseNeonTypeContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseNitroContainer.visibility = View.GONE
                        tuningLayoutBinding.vinylsMenuRc.visibility = View.GONE
                        tuningLayoutBinding.chooseStroboscopeContainer.visibility = View.VISIBLE
                        return;
                    }

                    8 -> {
                        currentState = CurrentState.NITRO_STATE
                        resetParamsToDefault();
                        tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseNeonTypeContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseStroboscopeContainer.visibility = View.GONE
                        tuningLayoutBinding.vinylsMenuRc.visibility = View.GONE
                        tuningLayoutBinding.chooseNitroContainer.visibility = View.VISIBLE
                        return;
                    }

                    6 -> {
                        currentState = CurrentState.VINYLS_STATE
                        resetParamsToDefault()
                        tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseNeonTypeContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseStroboscopeContainer.visibility = View.GONE
                        tuningLayoutBinding.chooseNitroContainer.visibility = View.GONE
                        tuningLayoutBinding.vinylsMenuRc.visibility = View.VISIBLE
                        return;
                    }

                    else -> return
                }

            }


        }
        neonTypeAdapter.itemClickListener = object : TuningAdapter.OnItemClickListener {
            override fun onItemClickListener(tuningItem: TuningItem?) {
                var num: Int? =
                    defaultCarSettingsMap.get(Integer.valueOf(TuningMenuType.NEON_COLOR.type))
                tuningItem?.type?.let { nativeChangeValue(TuningMenuType.NEON_TYPE.type, it) };
                if (num != null) {

                    if (tuningItem?.type == TuningNeonType.STATIC.type || tuningItem?.type == TuningNeonType.FLASHING.type) {
                        nativeChangeValue(
                            TuningMenuType.NEON_COLOR.type,
                            num
                        )
                    }
                }
                buyValue = tuningItem?.type!!
                setProductPrice(
                    tuningItem.name,
                    if (tuningItem.installed == 1) 0 else tuningItem.price
                )
            }

        }
        stroboscopeAdapter.itemClickListener = object : TuningAdapter.OnItemClickListener {
            override fun onItemClickListener(tuningItem: TuningItem?) {

                tuningItem?.type?.let { nativeChangeValue(TuningMenuType.STROBOSCOPES.type, it) }
                buyValue = tuningItem?.type!!
                setProductPrice(
                    tuningItem.name,
                    if (tuningItem.installed == 1) 0 else tuningItem.price
                )
            }

        }
        nitroAdapter.itemClickListener = object : TuningAdapter.OnItemClickListener {
            override fun onItemClickListener(tuningItem: TuningItem?) {
                buyValue = tuningItem?.type!!
                setProductPrice(
                    tuningItem.name,
                    if (tuningItem.installed == 1) 0 else tuningItem.price
                )
            }

        }
        vinylAdapter.vinylClickListener = object : VinylAdapter.OnVinylClickListener {
            override fun onVinylClickListener(vinylItem: VinylItem?) {
                nativeChangeValue(TuningMenuType.BODY_PAINTING.type, -1);
                if (vinylItem != null) {
                    nativeChangeValue(TuningMenuType.VINYLS.type, vinylItem.vinylId)

                    buyValue = vinylItem.vinylId
                    setProductPrice(
                        vinylItem.vinylName,
                        if (vinylItem.isInstalled) 0 else vinylItem.vinylPrice
                    )
                }
            }


        }
        setStartState()
        EasyAnimation.INSTANCE.setOnClickListenerWithAnim(tuningLayoutBinding.exitButton) {
            destroy()
        }
        EasyAnimation.INSTANCE.setOnClickListenerWithAnim(tuningLayoutBinding.buyButton) {
            var buyInfo: BuyInfo? = getBuyInfo()
            var stringJson: String? = JsonUtilKt.toStringJson(buyInfo)
            if (buyInfo != null && stringJson != null) {
                onSendDataServer(stringJson)
            }
        }
    }

    fun showColorSettings(tuningMenuType: TuningMenuType, z: Boolean, z2: Boolean) {
        var num: Int? = 0
        var num2: Int = 0
        val tuningLayoutBinding = getBinding() as TuningLayoutBinding
        tuningLayoutBinding.chooseNeonTypeContainer.visibility = View.GONE
        tuningLayoutBinding.chooseNitroContainer.visibility = View.GONE
        tuningLayoutBinding.vinylsMenuRc.visibility = View.GONE
        tuningLayoutBinding.chooseStroboscopeContainer.visibility = View.GONE
        if (!nativeIsAvailable(tuningMenuType.type)) {
            tuningLayoutBinding.buyButton.visibility = View.GONE
            tuningLayoutBinding.productNameContainer.visibility = View.GONE
            tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
            tuningLayoutBinding.priceContainer.visibility = View.GONE
            if (this.currentState == CurrentState.COLOR_NEON_STATE) {
                //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Установка цвета неона доступна только для типов: \"Статичный\" и \"Моргающий\"", NoticeType.ERROR, 0, 4, null as Any?)
            }
        } else if (this.currentState == CurrentState.WHEELS_PAINTING_STATE && this.currentWheel == 0) {
            tuningLayoutBinding.buyButton.visibility = View.GONE
            tuningLayoutBinding.productNameContainer.visibility = View.GONE
            tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
            tuningLayoutBinding.priceContainer.visibility = View.GONE
            //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Невозможно установить цвет на заводские колеса!", NoticeType.ERROR, 0, 4, null as Any?)
        } else if (this.currentState == CurrentState.HEADLIGHTS_COLOR_STATE && (defaultCarSettingsMap[Integer.valueOf(TuningMenuType.STROBOSCOPES.type)].also { num2 = it!! }) != null && num2 == 1
        ) {
            tuningLayoutBinding.buyButton.visibility = View.GONE
            tuningLayoutBinding.productNameContainer.visibility = View.GONE
            tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
            tuningLayoutBinding.priceContainer.visibility = View.GONE
            //NotificationUtils.`showNotification$default`(NotificationUtils.INSTANCE, "Невозможно установить цвет на полицейские стробоскопы!", NoticeType.ERROR, 0, 4, null as Any?)
        } else {
            val num3 = defaultCarSettingsMap[Integer.valueOf(tuningMenuType.type)]
            if (num3 != null) {
                tuningLayoutBinding.colorPicker.setInitialColor(rgbaToArgb(num3))
            }
            if (num3 != null) {
                num = Integer.valueOf(rgbaToArgb(num3))
            } else {
                num = null
            }
            tuningLayoutBinding.price.text = "0 ₽"
            val intValue = this.priceMap.getValue(Integer.valueOf(tuningMenuType.type))
            tuningLayoutBinding.chooseColorContainer.visibility = View.VISIBLE

            tuningLayoutBinding.colorPicker.setColorListener(object : ColorEnvelopeListener {
                override fun onColorSelected(colorEnvelope: ColorEnvelope?, fromUser: Boolean) {
                    colorEnvelope?.color?.let { tuningLayoutBinding.currentColorContainer.setCardBackgroundColor(it) }
                    val color = colorEnvelope?.color
                    if (num != null && num == color) {
                        tuningLayoutBinding.price.text = "0 ₽"
                    } else {
                        val textView = tuningLayoutBinding.price
                        textView.text = "$intValue ₽"
                    }
                    buyValue = colorEnvelope?.color?.let { argbToRgba(it) }!!
                    nativeChangeValue(tuningMenuType.type, buyValue)
                }

            })
            if (z) {
                tuningLayoutBinding.alphaSliderTitleContainer.visibility = View.VISIBLE
                tuningLayoutBinding.colorPickerAlphaSlide.visibility = View.VISIBLE
                tuningLayoutBinding.colorPicker.attachAlphaSlider(tuningLayoutBinding.colorPickerAlphaSlide)
            } else {
                tuningLayoutBinding.alphaSliderTitleContainer.visibility = View.GONE
                tuningLayoutBinding.colorPickerAlphaSlide.visibility = View.GONE
            }
            if (z2) {
                tuningLayoutBinding.brightnessSliderTitleContainer.visibility = View.VISIBLE
                tuningLayoutBinding.colorPickerBrightnessSlide.visibility = View.VISIBLE
                tuningLayoutBinding.colorPicker.attachBrightnessSlider(tuningLayoutBinding.colorPickerBrightnessSlide)
                return
            }
            tuningLayoutBinding.brightnessSliderTitleContainer.visibility = View.GONE
            tuningLayoutBinding.colorPickerBrightnessSlide.visibility = View.GONE
        }
    }


    private fun setStartState() {
        val tuningLayoutBinding = getBinding() as TuningLayoutBinding
        this.currentState = CurrentState.START_STATE
        addMenuItems()
        setProductPriceContainerInvisible()
        fillStartCarSettings()
        tuningLayoutBinding.chooseColorContainer.visibility = View.GONE
        tuningLayoutBinding.chooseNeonTypeContainer.visibility = View.GONE
        tuningLayoutBinding.chooseStroboscopeContainer.visibility = View.GONE
        tuningLayoutBinding.chooseNitroContainer.visibility = View.GONE
    }


    fun setProductPrice(str: String?, num: Int?) {

        tuningLayoutBinding.buyButton.visibility = View.VISIBLE
        tuningLayoutBinding.priceContainer.visibility = View.VISIBLE
        tuningLayoutBinding.productNameContainer.visibility = View.VISIBLE
        tuningLayoutBinding.productName.text = str
        if (num != null) {
            num
            val textView = tuningLayoutBinding.price
            textView.text = "$num ₽"
        }
    }

    private fun setProductPriceContainerInvisible() {
        tuningLayoutBinding.buyButton.visibility = View.GONE
        tuningLayoutBinding.priceContainer.visibility = View.GONE
        tuningLayoutBinding.productNameContainer.visibility = View.GONE
    }

    private fun addMenuItems() {
        menuAdapter.run {
            submitList(
                listOf(
                    TuningMenuItem(
                        TuningMenuType.NEON_TYPE
                    ), TuningMenuItem(
                        TuningMenuType.NEON_COLOR
                    ), TuningMenuItem(
                        TuningMenuType.HEADLIGHTS_COLOR
                    ), TuningMenuItem(
                        TuningMenuType.TINTING
                    ), TuningMenuItem(
                        TuningMenuType.BODY_PAINTING
                    ), TuningMenuItem(
                        TuningMenuType.WHEELS_PAINTING
                    ), TuningMenuItem(
                        TuningMenuType.VINYLS
                    ), TuningMenuItem(
                        TuningMenuType.STROBOSCOPES
                    ), TuningMenuItem(
                        TuningMenuType.NITRO
                    )
                )
            )
        }
    }

    private fun setBalance(i: Int) {
        val textView = (getBinding() as TuningLayoutBinding).cashAmount
        textView.text = "₽ " + dec.format(i)
    }

    private fun addNeonTypes(list: List<TuningItem>) {
        for (tuningItem in list) {
            if (tuningItem.installed == 1) {
                defaultCarSettingsMap.put(
                    Integer.valueOf(TuningMenuType.NEON_TYPE.type),
                    Integer.valueOf(tuningItem.type)
                )
            }
        }
        neonTypeAdapter.submitList(list)
    }

    private fun addStroboscopesTypes(list: List<TuningItem>) {
        for (tuningItem in list) {
            if (tuningItem.installed == 1) {
                defaultCarSettingsMap.put(
                    Integer.valueOf(TuningMenuType.STROBOSCOPES.type),
                    Integer.valueOf(tuningItem.type)
                )
            }
        }
        stroboscopeAdapter.submitList(list)
    }

    private fun addNitroTypes(list: List<TuningItem>) {
        for (tuningItem in list) {
            if (tuningItem.installed == 1) {
                defaultCarSettingsMap.put(
                    Integer.valueOf(TuningMenuType.NITRO.type),
                    Integer.valueOf(tuningItem.type)
                )
            }
        }
        nitroAdapter.submitList(list)
    }

    private fun fillStartCarSettings() {
        defaultCarSettingsMap.put(
            Integer.valueOf(TuningMenuType.HEADLIGHTS_COLOR.type),
            nativeGetCurrentValue(
                TuningMenuType.HEADLIGHTS_COLOR.type
            )
        )
        defaultCarSettingsMap.put(
            Integer.valueOf(TuningMenuType.TINTING.type), nativeGetCurrentValue(
                TuningMenuType.TINTING.type
            )
        )
        defaultCarSettingsMap.put(
            Integer.valueOf(TuningMenuType.BODY_PAINTING.type),
            nativeGetCurrentValue(
                TuningMenuType.BODY_PAINTING.type
            )
        )
        defaultCarSettingsMap.put(
            Integer.valueOf(TuningMenuType.WHEELS_PAINTING.type),
            nativeGetCurrentValue(
                TuningMenuType.WHEELS_PAINTING.type
            )
        )
    }

    fun resetParamsToDefault() {
        for ((key, value) in this.defaultCarSettingsMap) {
            nativeChangeValue((key as Number).toInt(), (value as Number).toInt())
        }
    }

    private fun updateParams(paramsInfo: ParamsInfo) {
        val type: Int = paramsInfo.type
        if (type == TuningMenuType.NEON_COLOR.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            showColorSettings(TuningMenuType.NEON_COLOR, false, false)
        } else if (type == TuningMenuType.HEADLIGHTS_COLOR.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            showColorSettings(TuningMenuType.HEADLIGHTS_COLOR, false, false)
        } else if (type == TuningMenuType.TINTING.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            showColorSettings(TuningMenuType.TINTING, true, true)
        } else if (type == TuningMenuType.BODY_PAINTING.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            showColorSettings(TuningMenuType.BODY_PAINTING, false, true)
        } else if (type == TuningMenuType.WHEELS_PAINTING.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            showColorSettings(TuningMenuType.BODY_PAINTING, false, true)
        } else if (type == TuningMenuType.NEON_TYPE.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            val currentList: MutableList<TuningItem> = neonTypeAdapter.currentList

            val iterable: Iterable<TuningItem> = currentList
            val arrayList: MutableList<TuningItem> = mutableListOf()
            for (tuningItem in iterable) {
                Intrinsics.checkNotNull(tuningItem)
                arrayList.add(tuningItem)
            }
            val list: MutableList<TuningItem> = mutableListOf()
            for (tuningItem2 in list) {
                tuningItem2.installed = if (tuningItem2.type == paramsInfo.value) 1 else 0
            }
            neonTypeAdapter.submitList(list)
            val num =
                defaultCarSettingsMap[Integer.valueOf(TuningMenuType.NEON_COLOR.type)]
            if (num != null) {
                val intValue: Int = num
                if (paramsInfo.value == TuningNeonType.STATIC.type || paramsInfo.value == TuningNeonType.FLASHING.type) {
                    nativeChangeValue(TuningMenuType.NEON_COLOR.type, intValue)
                }
            }
        } else if (type == TuningMenuType.STROBOSCOPES.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value))
            val currentList2: List<TuningItem> = stroboscopeAdapter.currentList

            val iterable2: Iterable<TuningItem> = currentList2
            val arrayList2: MutableList<TuningItem> = mutableListOf()
            for (tuningItem3 in iterable2) {
                Intrinsics.checkNotNull(tuningItem3)
                arrayList2.add(tuningItem3)
            }
            val list2: MutableList<TuningItem> = mutableListOf()
            for (tuningItem4 in list2) {
                tuningItem4.installed =  if (tuningItem4.type == paramsInfo.value) 1 else 0
            }
            stroboscopeAdapter.submitList(list2)
        } else if (type == TuningMenuType.NITRO.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            val currentList3: List<TuningItem> = nitroAdapter.currentList

            val iterable3: Iterable<TuningItem> = currentList3
            val arrayList3: MutableList<TuningItem> = mutableListOf()
            for (tuningItem5 in iterable3) {
                Intrinsics.checkNotNull(tuningItem5)
                arrayList3.add(tuningItem5)
            }
            val list3: MutableList<TuningItem> = mutableListOf()
            for (tuningItem6 in list3) {
                tuningItem6.installed = if (tuningItem6.type == paramsInfo.value) 1 else 0
            }
            nitroAdapter.submitList(list3)
        } else if (type == TuningMenuType.VINYLS.type) {
            defaultCarSettingsMap.put(
                Integer.valueOf(paramsInfo.type),
                Integer.valueOf(paramsInfo.value)
            )
            val items: Iterable<VinylItem?> = vinylAdapter.getItems()
            val arrayList4: MutableList<VinylItem?> = mutableListOf()
            for (vinylItem2 in items) {
                arrayList4.add(vinylItem2)
            }
            val list4: MutableList<VinylItem?> = mutableListOf()
            for (vinylItem in list4) {
                if (vinylItem != null) {
                    vinylItem.isInstalled = vinylItem.vinylId == paramsInfo.value
                }
            }
            vinylAdapter.setItems(list4)
            nativeChangeValue(TuningMenuType.VINYLS.type, paramsInfo.value)
        }
    }

    private fun setPriceInfo(list: List<PriceInfo>) {
        for (priceInfo in list) {
            priceMap.put(
                Integer.valueOf(priceInfo.type),
                Integer.valueOf(priceInfo.value)
            )
        }
    }

    fun getBuyInfo(): BuyInfo? {
        return when (currentState.ordinal) {
            1 -> BuyInfo(
                TuningMenuType.NEON_TYPE.type,
                this.buyValue
            )

            2 -> BuyInfo(
                TuningMenuType.NEON_COLOR.type,
                this.buyValue
            )

            3 -> BuyInfo(
                TuningMenuType.HEADLIGHTS_COLOR.type,
                this.buyValue
            )

            4 -> BuyInfo(
                TuningMenuType.TINTING.type,
                this.buyValue
            )

            5 -> BuyInfo(
                TuningMenuType.BODY_PAINTING.type,
                this.buyValue
            )

            7 -> BuyInfo(
                TuningMenuType.WHEELS_PAINTING.type,
                this.buyValue
            )

            9 -> BuyInfo(
                TuningMenuType.STROBOSCOPES.type,
                this.buyValue
            )

            10 -> BuyInfo(
                TuningMenuType.NITRO.type,
                this.buyValue
            )

            8 -> BuyInfo(
                TuningMenuType.VINYLS.type,
                this.buyValue
            )

            else -> null
        }
    }

    private fun setStartNeonColor(i: Int) {
        defaultCarSettingsMap.put(Integer.valueOf(TuningMenuType.NEON_COLOR.type), i)
    }

    private fun addVinyls(list: MutableList<VinylItem?>) {
        vinylAdapter.setItems(list)
    }


    override fun receivePacket(rpcid: Int, data: String?) {
        when (rpcid) {
            0 -> {
                if (data != null) {
                    setBalance(data.toInt())
                }
                return
            }

            1 -> {
                addNeonTypes(JsonUtilKt.toListModel(data, TuningItem::class.java))
                return
            }

            2 -> {
                addStroboscopesTypes(JsonUtilKt.toListModel(data, TuningItem::class.java))
                return
            }

            3 -> {
                addNitroTypes(JsonUtilKt.toListModel(data, TuningItem::class.java))
                return
            }

            4 -> {
                if (data != null) {
                    this.currentWheel = data.toInt()
                }
                return
            }

            5 -> {
                updateParams(
                    JsonUtilKt.toModel(data, ParamsInfo::class.java)
                )
                return
            }

            6 -> {
                setPriceInfo(JsonUtilKt.toListModel(data, PriceInfo::class.java))
                return
            }

            7 -> {
                if (data != null) {
                    setStartNeonColor(data.toInt())
                }
                return
            }

            8 -> {
                addVinyls(JsonUtilKt.toListModel(data, VinylItem::class.java))
                return
            }

            else -> return
        }
    }
    companion object {
        fun argbToRgba(i: Int): Int {
            return ((i and 255) shl 8) or (((i shr 16) and 255) shl 24) or (((i shr 8) and 255) shl 16) or ((i ushr 24) and 255)
        }

        fun rgbaToArgb(i: Int): Int {
            return ((i and 255) shl 24) or (((i ushr 24) and 255) shl 16) or (((i shr 16) and 255) shl 8) or ((i shr 8) and 255)
        }
    }
}