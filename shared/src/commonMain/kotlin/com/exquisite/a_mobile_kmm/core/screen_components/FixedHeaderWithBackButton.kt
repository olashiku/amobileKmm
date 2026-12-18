package com.exquisite.a_mobile_kmm.core.screen_components

import amobilekmm.shared.generated.resources.Res
import amobilekmm.shared.generated.resources.back_arrow
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.exquisite.a_mobile_kmm.core.theme.BrandColors
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsMedium11
import com.exquisite.a_mobile_kmm.core.theme.getPoppinsSemiBold18
import org.jetbrains.compose.resources.painterResource

/**
 * Screen header with a back button. When [step] and [totalSteps] are given it also shows
 * "Step x of N" under the title and a progress bar along the bottom, matching the
 * toilet rental stepper.
 */
@Composable
fun FixedHeaderWithBackButton(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    step: Int? = null,
    totalSteps: Int? = null
) {
    val showStepper = step != null && totalSteps != null && totalSteps > 0

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp, start = 5.dp, end = 5.dp, bottom = if (showStepper) 10.dp else 0.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Image(
                    painter = painterResource(Res.drawable.back_arrow),
                    contentDescription = "Back",
                )
            }
            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 52.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = getPoppinsSemiBold18(),
                    color = Color(0xFF252525),
                    textAlign = TextAlign.Center,
                    maxLines = if (showStepper) 1 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis
                )
                if (showStepper) {
                    Text(
                        text = "Step $step of $totalSteps",
                        style = getPoppinsMedium11(),
                        color = StepperColors.TextMuted
                    )
                }
            }
        }
        if (step != null && totalSteps != null && totalSteps > 0) {
            StepProgressBar(step = step, totalSteps = totalSteps)
        }
    }
}

@Composable
fun StepProgressBar(step: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    val progress by animateFloatAsState((step.toFloat() / totalSteps).coerceIn(0f, 1f))
    Box(modifier.fillMaxWidth().height(3.dp).background(StepperColors.Track)) {
        Box(
            Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topEnd = 99.dp, bottomEnd = 99.dp))
                .background(Brush.horizontalGradient(listOf(StepperColors.Brand, StepperColors.BrandBright)))
        )
    }
}

/** Stepper tokens, shared with the toilet rental stepper via [BrandColors]. */
private object StepperColors {
    val Brand = BrandColors.Primary
    val BrandBright = BrandColors.PrimaryBright
    val Track = Color(0xFFE2E8F0)
    val TextMuted = Color(0xFF64748B)
}
