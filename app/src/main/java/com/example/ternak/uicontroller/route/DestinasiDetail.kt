package com.example.ternak.uicontroller.route

import com.example.ternak.R

object DestinasiDetail : DestinasiNavigasi {
    override val route = "item_detail"
    override val titleRes = R.string.detail_ternak
    const val itemIdArg = "idTernak"
    val routeWithArgs = "$route/{$itemIdArg}"
}