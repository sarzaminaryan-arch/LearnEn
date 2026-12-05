package ir.laxipatem.lexiflash.importer

import ir.laxipatem.lexiflash.data.model.VocabJson
import java.util.Locale

/**
 * Small, project-curated English-to-Persian glossary used for subtitle imports.
 *
 * It deliberately does not pretend to translate a whole sentence. Known
 * content words are attached to the answer side of a card; unknown words are
 * left alone rather than given a guessed meaning. Learners can still edit the
 * full sentence translation in the import preview.
 */
object CuratedVocabulary {
    private val meanings = mapOf(
        "about" to "دربارهٔ؛ تقریباً",
        "afraid" to "ترسیده؛ نگران",
        "air" to "هوا",
        "alone" to "تنها",
        "answer" to "پاسخ؛ جواب دادن",
        "appear" to "ظاهر شدن؛ به نظر رسیدن",
        "arrive" to "رسیدن",
        "believe" to "باور کردن",
        "book" to "کتاب",
        "break" to "شکستن؛ وقفه",
        "bring" to "آوردن",
        "build" to "ساختن",
        "care" to "اهمیت دادن؛ مراقبت",
        "change" to "تغییر؛ تغییر دادن",
        "child" to "کودک",
        "children" to "کودکان",
        "choose" to "انتخاب کردن",
        "close" to "بستن؛ نزدیک",
        "come" to "آمدن",
        "continue" to "ادامه دادن",
        "could" to "توانستن؛ می‌توانست",
        "danger" to "خطر",
        "daughter" to "دختر؛ دخترِ کسی",
        "day" to "روز",
        "decide" to "تصمیم گرفتن",
        "different" to "متفاوت",
        "earth" to "زمین؛ سیارهٔ زمین",
        "enough" to "کافی",
        "equation" to "معادله",
        "expect" to "انتظار داشتن؛ پیش‌بینی کردن",
        "family" to "خانواده",
        "far" to "دور",
        "fear" to "ترس",
        "feel" to "احساس کردن",
        "find" to "پیدا کردن",
        "follow" to "دنبال کردن؛ پیروی کردن",
        "future" to "آینده",
        "gravity" to "گرانش؛ جاذبه",
        "happen" to "اتفاق افتادن",
        "hard" to "سخت؛ دشوار",
        "hear" to "شنیدن",
        "help" to "کمک؛ کمک کردن",
        "hope" to "امید؛ امیدوار بودن",
        "however" to "بااین‌حال",
        "important" to "مهم",
        "impossible" to "غیرممکن",
        "inside" to "داخل؛ درون",
        "know" to "دانستن؛ شناختن",
        "leave" to "ترک کردن؛ رفتن",
        "life" to "زندگی",
        "light" to "نور؛ سبک",
        "live" to "زندگی کردن؛ زنده بودن",
        "look" to "نگاه کردن؛ به نظر رسیدن",
        "love" to "عشق؛ دوست داشتن",
        "mean" to "معنی دادن؛ منظور داشتن",
        "memory" to "خاطره؛ حافظه",
        "mission" to "مأموریت",
        "moment" to "لحظه",
        "must" to "باید؛ ناچار بودن",
        "need" to "نیاز داشتن؛ لازم بودن",
        "never" to "هرگز",
        "night" to "شب",
        "nothing" to "هیچ‌چیز",
        "notice" to "متوجه شدن؛ اطلاعیه",
        "now" to "اکنون؛ حالا",
        "old" to "قدیمی؛ پیر",
        "open" to "باز کردن؛ باز",
        "outside" to "بیرون؛ خارج از",
        "past" to "گذشته؛ از کنارِ",
        "people" to "مردم؛ افراد",
        "planet" to "سیاره",
        "possible" to "ممکن",
        "problem" to "مشکل؛ مسئله",
        "promise" to "قول؛ قول دادن",
        "remember" to "به یاد آوردن",
        "return" to "برگشتن؛ بازگرداندن",
        "right" to "درست؛ راست؛ حق",
        "safe" to "امن؛ سالم",
        "save" to "نجات دادن؛ ذخیره کردن",
        "science" to "علم",
        "ship" to "کشتی؛ فضاپیما",
        "should" to "باید؛ بهتر است",
        "signal" to "علامت؛ سیگنال",
        "solve" to "حل کردن",
        "space" to "فضا؛ جا",
        "stay" to "ماندن",
        "still" to "هنوز؛ بی‌حرکت",
        "survive" to "زنده ماندن؛ دوام آوردن",
        "take" to "گرفتن؛ بردن",
        "teach" to "یاد دادن",
        "think" to "فکر کردن",
        "though" to "بااین‌که؛ هرچند",
        "through" to "از میان؛ از طریق",
        "time" to "زمان؛ بار (مرتبه)",
        "together" to "باهم؛ در کنار هم",
        "trust" to "اعتماد؛ اعتماد کردن",
        "understand" to "فهمیدن؛ درک کردن",
        "wait" to "منتظر ماندن",
        "want" to "خواستن",
        "way" to "راه؛ روش",
        "whole" to "تمام؛ کل",
        "without" to "بدون",
        "world" to "جهان؛ دنیا",
        "year" to "سال"
    )

    private val ignored = setOf(
        "a", "an", "and", "are", "as", "at", "be", "been", "but", "by", "can", "did",
        "do", "does", "for", "from", "had", "has", "have", "he", "her", "here", "him",
        "his", "how", "i", "if", "in", "into", "is", "it", "its", "me", "my", "of", "on",
        "or", "our", "she", "so", "some", "that", "the", "their", "them", "there", "they",
        "this", "to", "us", "was", "we", "were", "what", "when", "where", "which", "who",
        "why", "will", "with", "you", "your"
    )

    /** Up to four distinct, known key words in their order of appearance. */
    fun forSentence(sentence: String): List<VocabJson> {
        val words = Regex("[A-Za-z]+(?:'[A-Za-z]+)?")
            .findAll(sentence)
            .map { it.value }
            .toList()
        val result = LinkedHashMap<String, VocabJson>()
        for (word in words) {
            val key = word.lowercase(Locale.ROOT).trimEnd('s')
            if (key in ignored) continue
            val meaning = meanings[key] ?: meanings[word.lowercase(Locale.ROOT)] ?: continue
            result.putIfAbsent(key, VocabJson(word = word, meaning = meaning))
            if (result.size == MAX_WORDS) break
        }
        return result.values.toList()
    }

    private const val MAX_WORDS = 4
}
