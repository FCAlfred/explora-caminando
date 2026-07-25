package com.example.exploracaminando

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Punto de entrada de Hilt. Genera el componente de dependencias a nivel
 * de aplicación (SingletonComponent) del que cuelgan todos los módulos.
 */
@HiltAndroidApp
class ExploraCaminandoApp : Application()
