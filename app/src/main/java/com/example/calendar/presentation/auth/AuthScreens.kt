
package com.example.calendar.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.calendar.R
import com.example.calendar.presentation.components.russianTextKeyboard
import com.example.calendar.presentation.components.russianLoginKeyboard
import com.example.calendar.presentation.components.russianPasswordKeyboard
import com.example.calendar.presentation.components.KeyboardLanguageSettingsButton


data class LoginUiState(
    val login: String = "",
    val password: String = "",
    val loginError: String? = null,
    val passwordError: String? = null,
    val error: String? = null,
    val errorRes: Int? = null,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val username: String = "",
    val login: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val loginError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val error: String? = null,
    val errorRes: Int? = null,
    val isLoading: Boolean = false
)

@Composable
private fun PasswordField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    error: String?,
    enabled: Boolean
) {
    var visible by remember {
        mutableStateOf(false)
    }

    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        keyboardOptions = russianPasswordKeyboard,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = true,
        visualTransformation = if (visible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(
                onClick = { visible = !visible }
            ) {
                Icon(
                    imageVector = if (visible) {
                        Icons.Default.VisibilityOff
                    } else {
                        Icons.Default.Visibility
                    },
                    contentDescription = if (visible) {
                        stringResource(R.string.auth_hide_password)
                    } else {
                        stringResource(R.string.auth_show_password)
                    }
                )
            }
        },
        isError = error != null,
        supportingText = error?.let {
            { Text(it) }
        }
    )
}

@Composable
fun LoginScreen(
    state: LoginUiState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Text(
            text = stringResource(R.string.auth_sign_in_title),
            style = MaterialTheme.typography.headlineLarge
        )

        OutlinedTextField(
            value = state.login,
            onValueChange = onLoginChange,
            keyboardOptions = russianLoginKeyboard,
            label = { Text(stringResource(R.string.auth_login)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.loginError != null,
            supportingText = state.loginError?.let { error ->
                { Text(error) }
            }
        )

        PasswordField(
            value = state.password,
            onChange = onPasswordChange,
            label = stringResource(R.string.auth_password),
            error = state.passwordError,
            enabled = !state.isLoading
        )

        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
        state.errorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = onLoginClick,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.auth_sign_in))
            }
        }

        TextButton(
            onClick = onRegisterClick,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.auth_create_account))
        }
        KeyboardLanguageSettingsButton(Modifier.fillMaxWidth())
    }
}

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onUsernameChange: (String) -> Unit,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.auth_registration_title),
            style = MaterialTheme.typography.headlineLarge
        )

        OutlinedTextField(
            value = state.username,
            onValueChange = onUsernameChange,
            keyboardOptions = russianTextKeyboard,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.auth_display_name)) },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.usernameError != null,
            supportingText = state.usernameError?.let { error ->
                { Text(error) }
            }
        )

        OutlinedTextField(
            value = state.login,
            onValueChange = onLoginChange,
            keyboardOptions = russianLoginKeyboard,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.auth_login)) },
            singleLine = true,
            enabled = !state.isLoading,
            isError = state.loginError != null,
            supportingText = state.loginError?.let { error ->
                { Text(error) }
            }
        )

        PasswordField(
            value = state.password,
            onChange = onPasswordChange,
            label = stringResource(R.string.auth_password),
            error = state.passwordError,
            enabled = !state.isLoading
        )

        PasswordField(
            value = state.confirmPassword,
            onChange = onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password),
            error = state.confirmPasswordError,
            enabled = !state.isLoading
        )

        state.error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }
        state.errorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = onRegisterClick,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(stringResource(R.string.auth_register))
            }
        }

        TextButton(
            onClick = onLoginClick,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.auth_existing_account))
        }
        KeyboardLanguageSettingsButton(Modifier.fillMaxWidth())
    }
}
