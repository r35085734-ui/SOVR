package com.sovr.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.sovr.app.SovrApp

/** Convenience access to the Application-scoped dependency container. */
@Composable
fun sovrApp(): SovrApp = LocalContext.current.applicationContext as SovrApp
