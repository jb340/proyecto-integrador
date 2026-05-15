package com.example.proyectointegrador.core

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REPORT_LIST = "reports/list"
    const val REPORT_CREATE = "reports/create"
    const val CAMERA = "camera"

    private const val REPORT_DETAIL_BASE = "reports/detail"
    const val REPORT_DETAIL_ARG = "id"
    const val REPORT_DETAIL = "$REPORT_DETAIL_BASE/{$REPORT_DETAIL_ARG}"
    fun reportDetail(id: String) = "$REPORT_DETAIL_BASE/$id"
}
