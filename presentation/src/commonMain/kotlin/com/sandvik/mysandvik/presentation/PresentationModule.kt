package com.sandvik.mysandvik.presentation

import com.sandvik.mysandvik.presentation.shell.ShellViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presentationModule = module {
    viewModelOf(::ShellViewModel)
}
