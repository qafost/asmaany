package com.qafost.asmaany.data

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * إشعار لكل الأغلفة إن فيه غلاف اتغيّر. أي واجهة بتعرض غلاف بتراقب
 * الرقم ده، فلما يزيد بتعيد القراءة فورًا — من غير إعادة تشغيل التطبيق.
 */
object ArtworkBus {
    val version = MutableStateFlow(0)

    fun changed() {
        version.value = version.value + 1
    }
}
