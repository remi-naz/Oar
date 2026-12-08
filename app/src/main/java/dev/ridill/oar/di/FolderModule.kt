package dev.ridill.oar.di

import dev.ridill.oar.core.data.db.OarDatabase
import dev.ridill.oar.folders.data.local.FolderPagedQueryBuilder
import dev.ridill.oar.folders.data.repository.AddEditFolderRepositoryImpl
import dev.ridill.oar.folders.data.repository.FolderDetailsRepositoryImpl
import dev.ridill.oar.folders.data.repository.FolderListRepositoryImpl
import dev.ridill.oar.folders.domain.repository.AddEditFolderRepository
import dev.ridill.oar.folders.domain.repository.FolderDetailsRepository
import dev.ridill.oar.folders.domain.repository.FolderListRepository
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import dev.ridill.oar.folders.presentation.allFolders.AllFoldersViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import org.koin.core.module.dsl.viewModelOf

val folderModule = module {
    factory { get<OarDatabase>().folderDao() }
    factoryOf(::FolderPagedQueryBuilder)
    factory<FolderListRepository> {
        FolderListRepositoryImpl(
            folderDao = get(),
            queryBuilder = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }
    factoryOf(::FolderDetailsRepositoryImpl) bind FolderDetailsRepository::class
    factoryOf(::AddEditFolderRepositoryImpl) bind AddEditFolderRepository::class

    viewModelOf(::AddEditFolderViewModel)
    viewModelOf(::AllFoldersViewModel)
    viewModelOf(::FolderDetailsViewModel)
    viewModelOf(::FolderSelectionViewModel)
}
