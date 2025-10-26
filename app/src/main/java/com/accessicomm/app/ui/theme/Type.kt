package com.accessicomm.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * AccessiComm Typography
 * 
 * Designed for accessibility with clear, readable fonts and appropriate sizes
 * following WCAG 2.1 AA guidelines
 */
val AccessiCommFontFamily = FontFamily.Default

val AccessiCommTypography = Typography(
    // Display styles for large headings
    displayLarge = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    
    // Headline styles for section headers
    headlineLarge = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    
    // Title styles for card headers and important text
    titleLarge = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    
    // Body styles for main content
    bodyLarge = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    
    // Label styles for buttons and labels
    labelLarge = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AccessiCommFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)

/**
 * Accessibility-focused typography variants
 */
object AccessiCommAccessibilityTypography {
    
    /**
     * Large text variant for users with visual impairments
     */
    val LargeTextTypography = Typography(
        displayLarge = AccessiCommTypography.displayLarge.copy(fontSize = 72.sp),
        displayMedium = AccessiCommTypography.displayMedium.copy(fontSize = 60.sp),
        displaySmall = AccessiCommTypography.displaySmall.copy(fontSize = 48.sp),
        headlineLarge = AccessiCommTypography.headlineLarge.copy(fontSize = 40.sp),
        headlineMedium = AccessiCommTypography.headlineMedium.copy(fontSize = 36.sp),
        headlineSmall = AccessiCommTypography.headlineSmall.copy(fontSize = 32.sp),
        titleLarge = AccessiCommTypography.titleLarge.copy(fontSize = 28.sp),
        titleMedium = AccessiCommTypography.titleMedium.copy(fontSize = 20.sp),
        titleSmall = AccessiCommTypography.titleSmall.copy(fontSize = 18.sp),
        bodyLarge = AccessiCommTypography.bodyLarge.copy(fontSize = 20.sp),
        bodyMedium = AccessiCommTypography.bodyMedium.copy(fontSize = 18.sp),
        bodySmall = AccessiCommTypography.bodySmall.copy(fontSize = 16.sp),
        labelLarge = AccessiCommTypography.labelLarge.copy(fontSize = 18.sp),
        labelMedium = AccessiCommTypography.labelMedium.copy(fontSize = 16.sp),
        labelSmall = AccessiCommTypography.labelSmall.copy(fontSize = 14.sp)
    )
    
    /**
     * Extra large text variant for maximum accessibility
     */
    val ExtraLargeTextTypography = Typography(
        displayLarge = AccessiCommTypography.displayLarge.copy(fontSize = 96.sp),
        displayMedium = AccessiCommTypography.displayMedium.copy(fontSize = 80.sp),
        displaySmall = AccessiCommTypography.displaySmall.copy(fontSize = 64.sp),
        headlineLarge = AccessiCommTypography.headlineLarge.copy(fontSize = 56.sp),
        headlineMedium = AccessiCommTypography.headlineMedium.copy(fontSize = 48.sp),
        headlineSmall = AccessiCommTypography.headlineSmall.copy(fontSize = 40.sp),
        titleLarge = AccessiCommTypography.titleLarge.copy(fontSize = 36.sp),
        titleMedium = AccessiCommTypography.titleMedium.copy(fontSize = 28.sp),
        titleSmall = AccessiCommTypography.titleSmall.copy(fontSize = 24.sp),
        bodyLarge = AccessiCommTypography.bodyLarge.copy(fontSize = 28.sp),
        bodyMedium = AccessiCommTypography.bodyMedium.copy(fontSize = 24.sp),
        bodySmall = AccessiCommTypography.bodySmall.copy(fontSize = 20.sp),
        labelLarge = AccessiCommTypography.labelLarge.copy(fontSize = 24.sp),
        labelMedium = AccessiCommTypography.labelMedium.copy(fontSize = 20.sp),
        labelSmall = AccessiCommTypography.labelSmall.copy(fontSize = 18.sp)
    )
    
    /**
     * High contrast typography with bold weights
     */
    val HighContrastTypography = Typography(
        displayLarge = AccessiCommTypography.displayLarge.copy(fontWeight = FontWeight.Black),
        displayMedium = AccessiCommTypography.displayMedium.copy(fontWeight = FontWeight.Black),
        displaySmall = AccessiCommTypography.displaySmall.copy(fontWeight = FontWeight.Black),
        headlineLarge = AccessiCommTypography.headlineLarge.copy(fontWeight = FontWeight.Black),
        headlineMedium = AccessiCommTypography.headlineMedium.copy(fontWeight = FontWeight.Black),
        headlineSmall = AccessiCommTypography.headlineSmall.copy(fontWeight = FontWeight.Black),
        titleLarge = AccessiCommTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = AccessiCommTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
        titleSmall = AccessiCommTypography.titleSmall.copy(fontWeight = FontWeight.Bold),
        bodyLarge = AccessiCommTypography.bodyLarge.copy(fontWeight = FontWeight.Medium),
        bodyMedium = AccessiCommTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
        bodySmall = AccessiCommTypography.bodySmall.copy(fontWeight = FontWeight.Medium),
        labelLarge = AccessiCommTypography.labelLarge.copy(fontWeight = FontWeight.Bold),
        labelMedium = AccessiCommTypography.labelMedium.copy(fontWeight = FontWeight.Bold),
        labelSmall = AccessiCommTypography.labelSmall.copy(fontWeight = FontWeight.Bold)
    )
}
