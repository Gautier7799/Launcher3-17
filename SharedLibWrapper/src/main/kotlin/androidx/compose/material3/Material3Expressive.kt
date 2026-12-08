package androidx.compose.material3

import androidx.compose.ui.text.TextStyle

@RequiresOptIn(
    "This is an experimental Material3 Expressive API.",
    RequiresOptIn.Level.WARNING
)
@Retention(AnnotationRetention.BINARY)
public annotation class ExperimentalMaterial3ExpressiveApi

public val Typography.headlineSmallEmphasized: TextStyle
    get() = headlineSmall

public val Typography.titleMediumEmphasized: TextStyle
    get() = titleMedium

public val Typography.labelLargeEmphasized: TextStyle
    get() = labelLarge
