package com.traveo.app.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import com.traveo.app.core.designsystem.shimmer.ShimmerTone
import com.traveo.app.core.designsystem.shimmer.shimmer

/**
 * Loads a remote image URL with Coil and displays a shimmer overlay while loading
 * instead of a static placeholder drawable.
 */
@Composable
fun TraveoAsyncImage(
    imageUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    contentScale: ContentScale = ContentScale.Crop,
    shimmerTone: ShimmerTone = ShimmerTone.OnLight,
    @DrawableRes previewDrawableRes: Int? = null
) {
    if (imageUrl.isNullOrBlank()) {
        if (previewDrawableRes != null) {
            Image(
                painter = painterResource(id = previewDrawableRes),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        } else {
            Box(
                modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        return
    }

    val painter = rememberAsyncImagePainter(model = imageUrl)
    val state = painter.state

    Box(modifier = modifier) {
        if (state is AsyncImagePainter.State.Error) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        } else {
            Image(
                painter = painter,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
            if (state is AsyncImagePainter.State.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .shimmer(visible = true, shape = shape, tone = shimmerTone)
                )
            }
        }
    }
}
