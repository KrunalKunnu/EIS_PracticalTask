package com.square.repos

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Base Application class that initializes Hilt dependency injection.
 *
 * @author Krunal Pujara
 */
@HiltAndroidApp
class SquareReposApp : Application()
