package com.qafost.asmaany.data

/**
 * محطات الراديو المصري.
 *
 * كل رابط هنا اتأكد إنه بيرجّع صوت MP3 حقيقي (مش صفحة ويب ولا 404).
 * لو محطة وقفت بث، الرابط بيتشال من هنا وبس.
 */
object RadioStations {

    val all: List<RadioStation> = listOf(
        RadioStation(
            id = "nogoum",
            name = "نجوم إف إم",
            tagline = "100.6 · راديو الشباب والهيتس",
            streamUrl = "https://stream.radiojar.com/8s5u5tpdtwzuv",
        ),
    )
}
