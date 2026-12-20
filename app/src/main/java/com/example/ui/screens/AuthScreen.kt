package com.example.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.auth.DeviceGoogleSignInHelper
import com.example.data.auth.DeviceSignInResult
import com.example.model.AppLanguage
import com.example.model.LocalizedStrings
import com.example.model.Phase1Catalog
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.state.AuthFormError
import com.example.ui.state.AuthMode
import com.example.ui.theme.LocalStudioColors
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    language: AppLanguage,
    strings: LocalizedStrings,
    authMode: AuthMode,
    isLoading: Boolean,
    authError: AuthFormError?,
    onLanguageSelected: (AppLanguage) -> Unit,
    onBackClick: () -> Unit,
    onModeChange: (AuthMode) -> Unit,
    onClearError: () -> Unit,
    onDeviceGoogleSignedIn: (email: String, displayName: String) -> Unit,
    onLoginSubmit: (email: String, password: String) -> Unit,
    onRegisterSubmit: (name: String, email: String, password: String, categoryId: String, handle: String) -> Unit,
) {
    BackHandler(onBack = onBackClick)

    val isHindi = language == AppLanguage.HINDI
    val studio = LocalStudioColors.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var deviceAuthBusy by remember { mutableStateOf(false) }
    var deviceAuthNote by remember { mutableStateOf<String?>(null) }

    val accountChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val pickedEmail = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME).orEmpty()
            if (pickedEmail.isNotBlank()) {
                deviceAuthNote = null
                onDeviceGoogleSignedIn(pickedEmail, pickedEmail.substringBefore('@'))
            }
        } else {
            deviceAuthNote = strings.authDeviceGoogleCancelled
        }
    }

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var channelHandle by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("technology") }
    var passwordVisible by remember { mutableStateOf(false) }
    var categoryMenuOpen by remember { mutableStateOf(false) }

    val errorMessage = when (authError) {
        AuthFormError.NAME_REQUIRED -> strings.errNameRequired
        AuthFormError.EMAIL_INVALID -> strings.errEmailInvalid
        AuthFormError.PASSWORD_SHORT -> strings.errPasswordShort
        AuthFormError.EMAIL_EXISTS -> strings.errEmailExists
        AuthFormError.INVALID_CREDENTIALS -> strings.errInvalidCredentials
        AuthFormError.GENERIC -> strings.errGeneric
        null -> null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.testTag("auth_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.authBack,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                LanguageTogglePill(
                    selectedLanguage = language,
                    onSelect = onLanguageSelected,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (authMode == AuthMode.REGISTER) strings.authCreateTitle else strings.authLoginTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = if (authMode == AuthMode.REGISTER) strings.authCreateSubtitle else strings.authLoginSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Honest Local-Only notice
            LocalModeNoticeBanner(text = strings.authLocalOnlyBanner)

            // Direct Device Google / YouTube Account Login Button
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.info.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            deviceAuthNote = null
                            coroutineScope.launch {
                                deviceAuthBusy = true
                                val res = DeviceGoogleSignInHelper.signInWithDeviceGoogle(context)
                                deviceAuthBusy = false
                                when (res) {
                                    is DeviceSignInResult.Success -> {
                                        onDeviceGoogleSignedIn(res.account.email, res.account.displayName)
                                    }
                                    DeviceSignInResult.Cancelled -> {
                                        deviceAuthNote = strings.authDeviceGoogleCancelled
                                    }
                                    DeviceSignInResult.NoDeviceAccount -> {
                                        // Try native device Google account chooser as fallback
                                        try {
                                            accountChooserLauncher.launch(
                                                DeviceGoogleSignInHelper.createGoogleAccountChooserIntent(),
                                            )
                                        } catch (_: Exception) {
                                            deviceAuthNote = strings.authDeviceGoogleNoAccount
                                        }
                                    }
                                    is DeviceSignInResult.Error -> {
                                        // Fall back to system Google account chooser so already-logged-in accounts still work
                                        try {
                                            accountChooserLauncher.launch(
                                                DeviceGoogleSignInHelper.createGoogleAccountChooserIntent(),
                                            )
                                        } catch (_: Exception) {
                                            deviceAuthNote = res.message
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading && !deviceAuthBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = studio.info,
                            contentColor = Color(0xFF04141F),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_device_google_button"),
                    ) {
                        if (deviceAuthBusy) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = Color(0xFF04141F),
                                modifier = Modifier.size(18.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.authDeviceGoogleBtn,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }

                    val note = deviceAuthNote
                    if (!note.isNullOrBlank()) {
                        Text(
                            text = note,
                            style = MaterialTheme.typography.bodySmall,
                            color = studio.warning,
                        )
                    }
                }
            }

            // Divider between Device Login & Manual Login
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = studio.subtleBorder)
                Text(
                    text = strings.authDeviceGoogleOrManual,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = studio.subtleBorder)
            }

            // Login / Register segmented switch
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    AuthModeTab(
                        label = strings.tabRegister,
                        selected = authMode == AuthMode.REGISTER,
                        testTag = "auth_tab_register",
                        modifier = Modifier.weight(1f),
                        onClick = { onModeChange(AuthMode.REGISTER) },
                    )
                    AuthModeTab(
                        label = strings.tabLogin,
                        selected = authMode == AuthMode.LOGIN,
                        testTag = "auth_tab_login",
                        modifier = Modifier.weight(1f),
                        onClick = { onModeChange(AuthMode.LOGIN) },
                    )
                }
            }

            // Form Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, studio.subtleBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AnimatedVisibility(visible = authMode == AuthMode.REGISTER) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                onClearError()
                            },
                            label = { Text(strings.fieldFullName) },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input"),
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            onClearError()
                        },
                        label = { Text(strings.fieldEmail) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input"),
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text(strings.fieldPassword) },
                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = if (authMode == AuthMode.LOGIN) ImeAction.Done else ImeAction.Next,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                    )

                    AnimatedVisibility(visible = authMode == AuthMode.REGISTER) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = channelHandle,
                                onValueChange = { channelHandle = it },
                                label = { Text(strings.fieldChannelHandle) },
                                placeholder = { Text(strings.fieldChannelHandleHint) },
                                leadingIcon = { Icon(Icons.Rounded.AlternateEmail, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_handle_input"),
                            )

                            Box(modifier = Modifier.fillMaxWidth()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { categoryMenuOpen = true }
                                        .testTag("auth_category_picker"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Category,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.fieldPrimaryCategory,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = Phase1Catalog.findCategoryName(selectedCategoryId, isHindi),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }

                                DropdownMenu(
                                    expanded = categoryMenuOpen,
                                    onDismissRequest = { categoryMenuOpen = false },
                                    modifier = Modifier.fillMaxWidth(0.82f),
                                ) {
                                    Phase1Catalog.categories.forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(if (isHindi) cat.nameHi else cat.nameEn) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = cat.icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            },
                                            onClick = {
                                                selectedCategoryId = cat.id
                                                categoryMenuOpen = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (authMode == AuthMode.LOGIN) {
                                onLoginSubmit(email, password)
                            } else {
                                onRegisterSubmit(fullName, email, password, selectedCategoryId, channelHandle)
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_submit_button"),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Text(
                                text = if (authMode == AuthMode.LOGIN) strings.btnLoginSubmit else strings.btnRegisterSubmit,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        tonalElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
