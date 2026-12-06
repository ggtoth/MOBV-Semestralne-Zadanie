package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.graphics.vector.ImageVector

data class PresetAvatar(
    val id: String,
    val name: String,
    val icon: ImageVector
)

object AvatarUtils {
    val PRESET_AVATARS = listOf(
        PresetAvatar("avatar_person", "Default", Icons.Default.Person),
        PresetAvatar("avatar_face", "Smiley", Icons.Default.Face),
        PresetAvatar("avatar_star", "Star", Icons.Default.Star),
        PresetAvatar("avatar_circle", "Circle", Icons.Default.AccountCircle),
        PresetAvatar("avatar_thumb", "Thumbs Up", Icons.Default.ThumbUp)
    )

    fun getPresetAvatarById(id: String?): PresetAvatar {
        return PRESET_AVATARS.find { it.id == id } ?: PRESET_AVATARS.first()
    }

    fun isCustomPhotoUri(uri: String?): Boolean {
        return uri != null && (uri.startsWith("content://") || uri.startsWith("file://"))
    }
}
