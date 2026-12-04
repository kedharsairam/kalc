package com.kraft.calculator.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.kraft.ui.motion.KraftSprings
import com.kraft.ui.tokens.KraftRadius

/**
 * One design contract for every Kalc screen.
 *
 * This is the single source for shapes, press feedback and screen transitions. Each screen is
 * rebuilt against it rather than inventing its own radii or motion, which is what made the old
 * surfaces drift apart.
 */
object KalcDesign {
    /** Calculator keys are circular — answers the "first-party calculator" shape directly. */
    val Key: Shape = CircleShape

    /** Grouped cards and sheets: soft, continuous corners. */
    val Card: Shape = RoundedCornerShape(KraftRadius.Medium)
    val Sheet: Shape = RoundedCornerShape(
        topStart = KraftRadius.Modal,
        topEnd = KraftRadius.Modal,
    )
    val Control: Shape = RoundedCornerShape(KraftRadius.Standard)

    /** Scientific-mode header: precise, sharp-edged controls. */
    val Sharp: Shape = RoundedCornerShape(KraftRadius.Small)

    /** Press feedback: keys dip to this scale and spring back. */
    const val PressScale = 0.90f
    const val SheetPressScale = 0.97f

    /** Spring specs. Reduce Motion collapses them to a snap via the shared presets. */
    fun press(reduceMotion: Boolean): AnimationSpec<Float> = KraftSprings.press(reduceMotion)
    fun pop(reduceMotion: Boolean): AnimationSpec<Float> = KraftSprings.pop(reduceMotion)
    fun entrance(reduceMotion: Boolean): AnimationSpec<Float> = KraftSprings.entrance(reduceMotion)

    /** Push a full screen in from the right; iOS NavigationController-style. */
    fun pushEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) fadeIn() else slideInHorizontally { it / 4 } + fadeIn()

    fun pushExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) fadeOut() else slideOutHorizontally { it / 4 } + fadeOut()

    /** Pop back: the incoming screen slides in from the left. */
    fun popEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) fadeIn() else slideInHorizontally { -it / 4 } + fadeIn()

    fun popExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) fadeOut() else slideOutHorizontally { -it / 4 } + fadeOut()

    /** Present a sheet: gentle upward scale + fade, like a modal card. */
    fun sheetEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) fadeIn() else scaleIn(initialScale = 0.94f) + fadeIn()

    fun sheetExit(reduceMotion: Boolean): ExitTransition =
        if (reduceMotion) fadeOut() else androidx.compose.animation.scaleOut(targetScale = 0.96f) + fadeOut()

    /** Delicate entrance for list rows and result changes. */
    fun rowEnter(reduceMotion: Boolean): EnterTransition =
        if (reduceMotion) fadeIn() else fadeIn() + slideInHorizontally { it / 12 }

    /** Continuous, underdamped spring used for the large readout's value change. */
    val readout: AnimationSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )
}
