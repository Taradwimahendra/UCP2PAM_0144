package com.example.ternak.uicontroller.route

import com.example.ternak.R

object DestinasiEdit : DestinasiNavigasi {
    override val route = "item_edit"
    override val titleRes = R.string.edit_ternak
    const val itemIdArg = "idTernak"
    val routeWithArgs = "$route/{$itemIdArg}"
}