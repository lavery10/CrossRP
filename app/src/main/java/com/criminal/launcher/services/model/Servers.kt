package com.criminal.launcher.services.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName


class Servers(val color: String, val dopname: String, val name: String, val online: Int, val maxonline: Int, val action: Boolean, val lock: Boolean) {
    var isSelected = false;
}
