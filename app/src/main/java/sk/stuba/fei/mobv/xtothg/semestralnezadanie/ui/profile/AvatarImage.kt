package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

@Composable
fun AvatarImage(
    avatarUri: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    if (avatarUri != null && avatarUri.startsWith("content://")) {
        Image(
            painter = rememberAsyncImagePainter(avatarUri),
            contentDescription = "Profile Photo",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
    } else {
        val avatar = AvatarUtils.getPresetAvatarById(avatarUri)
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = modifier
                .size(size)
                .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
        ) {
            Icon(
                imageVector = avatar.icon,
                contentDescription = avatar.name,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier
                    .padding(size * 0.16f)
                    .fillMaxSize()
            )
        }
    }
}
