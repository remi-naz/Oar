package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.core.data.service.JdkUnicodeNormalizer
import dev.ridill.oar.core.domain.service.UnicodeNormalizer
import dev.ridill.oar.tags.data.local.TagPagedQueryBuilder
import dev.ridill.oar.tags.data.repository.TagsRepositoryImpl
import dev.ridill.oar.tags.domain.repository.TagsRepository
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
    factory<UnicodeNormalizer> { JdkUnicodeNormalizer() }
    factoryOf(::TextNormalizer)
    factoryOf(::TrigramGenerator)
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
