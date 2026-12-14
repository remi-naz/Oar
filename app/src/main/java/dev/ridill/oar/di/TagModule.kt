package dev.ridill.oar.di

import dev.ridill.oar.tags.data.repository.TagsRepositoryImpl
import dev.ridill.oar.tags.domain.repository.TagsRepository
import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.tags.presentation.allTags.AllTagsViewModel
import dev.ridill.oar.tags.presentation.tagSelection.TagSelectionViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tagModule = module {
    factory<TagsRepository> {
        TagsRepositoryImpl(
            dao = get(),
            trigramDao = get(),
            queryBuilder = get(),
            textNormalizer = get(),
            trigramGenerator = get(),
            fuzzyTagScorer = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }

    viewModelOf(::AddEditTagViewModel)
    viewModelOf(::AllTagsViewModel)
    viewModelOf(::TagSelectionViewModel)
}
