package org.chyavorec.core

/**
 * Кога лента (долната навигация) се отдръпва при превъртане на дълъг списък и кога се връща.
 *
 * Надолу по списъка — едва след [hideAfter] непрекъснато превъртане (дребно трепване на пръста не
 * я мести); нагоре — почти веднага, след [showAfter]. Мерките са в dp. Краищата на списъка, смяната
 * на раздела и късото съдържание не са тук: тогава екранът вика направо [show].
 *
 * Без нишки: само за главната.
 */
class ScrollAwayBar(private val hideAfter: Float = HIDE_AFTER_DP, private val showAfter: Float = SHOW_AFTER_DP) {
    /** Лентата е отдръпната. */
    var hidden: Boolean = false
        private set

    /** Изминатото в текущата посока (dp): положително — надолу по списъка, отрицателно — нагоре. */
    private var travel = 0f

    /**
     * Превъртане с [down] dp (положително — към края на списъка). [mayHide] — списъкът е дълъг, не е
     * в началото си и до края му има още: иначе лентата не се отдръпва (но вече отдръпнатата остава,
     * докато не се превърти нагоре или до края). Връща новото [hidden].
     */
    fun onScroll(down: Float, mayHide: Boolean): Boolean {
        if (down == 0f || down.isNaN()) return hidden
        if ((down > 0f) != (travel > 0f)) travel = 0f
        travel += down
        when {
            travel <= -showAfter -> hidden = false
            // Пътят до мястото, от което може да се скрие, не се брои.
            travel > 0f && !mayHide -> travel = 0f
            travel >= hideAfter -> hidden = true
        }
        return hidden
    }

    /** Лентата е на мястото си; следващото скриване започва да се брои отначало. */
    fun show() {
        hidden = false
        travel = 0f
    }

    companion object {
        const val HIDE_AFTER_DP = 40f
        const val SHOW_AFTER_DP = 6f

        /** Най-малко толкова реда под последния видим, за да си струва лентата да се отдръпне. */
        const val MIN_ROWS_LEFT = 4

        /**
         * Дълъг ли е списъкът оттук нататък: след последния видим ред [lastVisible] (от 0) от общо
         * [total] има поне [MIN_ROWS_LEFT] — иначе лентата би се скрила само за да се върне веднага.
         */
        fun enoughLeft(lastVisible: Int, total: Int): Boolean = lastVisible >= 0 && total - 1 - lastVisible >= MIN_ROWS_LEFT
    }
}
