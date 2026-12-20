package com.qafost.asmaany.data

/**
 * محطات الراديو المصري.
 *
 * كل رابط هنا اتأكد إنه بيرجّع صوت MP3 حقيقي (مش صفحة ويب ولا 404)،
 * وكله HTTPS عشان أندرويد مايبلوكش البث.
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
        RadioStation(
            id = "nilefm",
            name = "نايل إف إم",
            tagline = "104.2 · الموسيقى الأجنبية في مصر",
            streamUrl = "https://audio.nrpstream.com/listen/nile_fm/radio.mp3",
        ),
        RadioStation(
            id = "radyo90",
            name = "راديو ٩٠ ٩٠",
            tagline = "90.0 · بث مباشر",
            streamUrl = "https://9090streaming.mobtada.com/9090FMEGYPT",
        ),
    )
}
