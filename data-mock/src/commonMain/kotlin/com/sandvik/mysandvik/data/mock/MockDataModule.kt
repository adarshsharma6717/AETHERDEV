package com.sandvik.mysandvik.data.mock

import org.koin.dsl.module

/** Binds mock implementations of the domain repositories. Swap this module to connect a real data source. */
val mockDataModule = module { }
