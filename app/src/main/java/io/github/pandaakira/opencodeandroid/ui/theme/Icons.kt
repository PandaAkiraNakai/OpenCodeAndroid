package io.github.pandaakira.opencodeandroid.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InsertDriveFile
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TextSnippet
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.ui.graphics.vector.ImageVector

object OpenCodeIcons {
    fun add(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Add
        else -> Icons.Filled.Add
    }

    fun arrowBack(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.ArrowBack
        else -> Icons.Filled.ArrowBack
    }

    fun chat(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Chat
        else -> Icons.Filled.Chat
    }

    fun checkCircle(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.CheckCircle
        else -> Icons.Filled.CheckCircle
    }

    fun code(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Code
        else -> Icons.Filled.Code
    }

    fun delete(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Delete
        else -> Icons.Filled.Delete
    }

    fun error(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Error
        else -> Icons.Filled.Error
    }

    fun fileOpen(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.FileOpen
        else -> Icons.Filled.FileOpen
    }

    fun folder(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Folder
        else -> Icons.Filled.Folder
    }

    fun folderOpen(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.FolderOpen
        else -> Icons.Filled.FolderOpen
    }

    fun image(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Image
        else -> Icons.Filled.Image
    }

    fun insertDriveFile(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.InsertDriveFile
        else -> Icons.Filled.InsertDriveFile
    }

    fun keyboard(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Keyboard
        else -> Icons.Filled.Keyboard
    }

    fun movie(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Movie
        else -> Icons.Filled.Movie
    }

    fun musicNote(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.MusicNote
        else -> Icons.Filled.MusicNote
    }

    fun navigateNext(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.NavigateNext
        else -> Icons.Filled.NavigateNext
    }

    fun palette(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Palette
        else -> Icons.Filled.Palette
    }

    fun pictureAsPdf(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.PictureAsPdf
        else -> Icons.Filled.PictureAsPdf
    }

    fun refresh(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Refresh
        else -> Icons.Filled.Refresh
    }

    fun search(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Search
        else -> Icons.Filled.Search
    }

    fun send(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Send
        else -> Icons.Filled.Send
    }

    fun settings(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Settings
        else -> Icons.Filled.Settings
    }

    fun textSnippet(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.TextSnippet
        else -> Icons.Filled.TextSnippet
    }

    fun visibility(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Visibility
        else -> Icons.Filled.Visibility
    }

    fun visibilityOff(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.VisibilityOff
        else -> Icons.Filled.VisibilityOff
    }

    fun warning(style: ThemeIconStyle): ImageVector = when (style) {
        ThemeIconStyle.Rounded -> Icons.Rounded.Warning
        else -> Icons.Filled.Warning
    }
}
