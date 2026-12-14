package dev.ridill.oar.di

import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.tags.presentation.allTags.AllTagsViewModel
import dev.ridill.oar.tags.presentation.tagSelection.TagSelectionViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tagModule = module {
    viewModelOf(::AddEditTagViewModel)
    viewModelOf(::AllTagsViewModel)
    viewModelOf(::TagSelectionViewModel)
}
