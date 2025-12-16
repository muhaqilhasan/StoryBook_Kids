package id.akaruuu.storybook_kids

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Story(
    val id: String,
    val title: String,
    val category: String,
    val colorTheme: String,
    val audioFile: String, // Nama file musik di assets/audio/
    val coverImage: String, // Nama file gambar di assets/images/
    val desc: String,
    val pages: List<Page>
) : Parcelable

@Parcelize
data class Page(
    val text: String,
    val imageFile: String, // Nama file gambar halaman
    val bgColor: String
) : Parcelable