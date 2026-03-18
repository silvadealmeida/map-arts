package manoellribeiro.dev.martp.scenes.gallery

import manoellribeiro.dev.martp.R

enum class GalleryFilter(val labelResId: Int) {
    ALL(R.string.gallery_filter_all),
    RECENT(R.string.gallery_filter_recent),
    VIBRANT(R.string.gallery_filter_vibrant),
    MONOCHROME(R.string.gallery_filter_monochrome),
    DARK(R.string.gallery_filter_dark),
    LIGHT(R.string.gallery_filter_light),
    ABSTRACT(R.string.gallery_filter_abstract),
    URBAN(R.string.gallery_filter_urban),
    NATURE(R.string.gallery_filter_nature),
}
