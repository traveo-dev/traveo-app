package com.traveo.app.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.traveo.app.R
import com.traveo.app.core.designsystem.shimmer.shimmer

/**
 * Displays the user's profile avatar with Coil memory/disk caching.
 * Shows a circular shimmer while profile data or the remote image is loading,
 * and falls back to the default placeholder only when no avatar URL is set or loading fails.
 */
@Composable
fun ProfileAvatar(
    avatarUrl: String?,
    isLoading: Boolean = false,
    contentDescription: String = "Profile photo",
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.clip(CircleShape)) {
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shimmer(visible = true, shape = CircleShape)
            )
            return@Box
        }

        if (avatarUrl.isNullOrBlank()) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_logo),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            return@Box
        }

        val painter = rememberAsyncImagePainter(model = avatarUrl)
        val state = painter.state

        if (state is AsyncImagePainter.State.Error) {
            Image(
                painter = painterResource(id = R.drawable.img_profile_logo),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (state is AsyncImagePainter.State.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shimmer(visible = true, shape = CircleShape)
                )
            }
        }
    }
}
