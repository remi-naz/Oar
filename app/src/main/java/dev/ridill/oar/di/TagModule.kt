package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.tags.data.local.TagPagedQueryBuilder
import dev.ridill.oar.tags.data.repository.TagsRepositoryImpl
import dev.ridill.oar.tags.domain.repository.TagsRepository
import dev.ridill.oar.tags.domain.util.EditDistance
import dev.ridill.oar.tags.domain.util.FuzzyTagScorer
import dev.ridill.oar.tags.domain.util.TextNormalizer
import dev.ridill.oar.tags.domain.util.TrigramGenerator
import dev.ridill.oar.tags.presentation.addEditTag.AddEditTagViewModel
import dev.ridill.oar.tags.presentation.allTags.AllTagsViewModel
import dev.ridill.oar.tags.presentation.tagSelection.TagSelectionViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tagModule = module {
    factory { get<OarDatabase>().tagsDao() }
    factory { get<OarDatabase>().tagTrigramDao() }
    factoryOf(::TagPagedQueryBuilder)
    factoryOf(::TextNormalizer)
    factoryOf(::TrigramGenerator)
    factoryOf(::EditDistance)
    factoryOf(::FuzzyTagScorer)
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
