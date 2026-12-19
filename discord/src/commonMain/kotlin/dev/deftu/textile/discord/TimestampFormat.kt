package dev.deftu.textile.discord

public enum class TimestampFormat(public val code: Char) {
    /** `16:20` */
    SHORT_TIME('t'),

    /** `16:20:30` */
    LONG_TIME('T'),

    /** `20/04/2026` */
    SHORT_DATE('d'),

    /** `20 April 2026` */
    LONG_DATE('D'),

    /** `20 April 2026 16:20` */
    SHORT_DATE_TIME('f'),

    /** `Monday, 20 April 2026 16:20` */
    LONG_DATE_TIME('F'),

    /** `2 months ago` */
    RELATIVE('R')
}
