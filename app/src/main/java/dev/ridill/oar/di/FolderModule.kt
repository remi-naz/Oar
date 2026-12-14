package dev.ridill.oar.di

import dev.ridill.oar.folders.data.repository.FolderListRepositoryImpl
import dev.ridill.oar.folders.domain.repository.FolderListRepository
import dev.ridill.oar.folders.presentation.addEditFolder.AddEditFolderViewModel
import dev.ridill.oar.folders.presentation.allFolders.AllFoldersViewModel
import dev.ridill.oar.folders.presentation.folderDetails.FolderDetailsViewModel
import dev.ridill.oar.folders.presentation.folderSelection.FolderSelectionViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val folderModule = module {
    factory<FolderListRepository> {
        FolderListRepositoryImpl(
            folderDao = get(),
            queryBuilder = get(),
            db = get(),
            applicationScope = get(OarQualifier.ApplicationScope)
        )
    }

    viewModelOf(::AddEditFolderViewModel)
    viewModelOf(::AllFoldersViewModel)
    viewModelOf(::FolderDetailsViewModel)
    viewModelOf(::FolderSelectionViewModel)
}
