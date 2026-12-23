package com.hakankuru.utep_android.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.hakankuru.utep_android.ui.components.SelectField
import com.hakankuru.utep_android.ui.components.SelectOption

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onLoginClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val fieldErrors = state.fieldErrors
    val busy = state.isLoading

    val selectedFaculty = state.faculties.firstOrNull { it.id == state.facultyId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Kayıt ol", style = MaterialTheme.typography.headlineMedium)

        SelectField(
            label = "Üniversite",
            options = state.universities.map { SelectOption(it.id, it.name) },
            selectedId = state.universityId,
            onSelected = viewModel::onUniversityChanged,
            enabled = !busy && state.universities.isNotEmpty(),
            errorText = fieldErrors[RegisterUiState.Field.UNIVERSITY],
        )

        SelectField(
            label = "Fakülte",
            options = state.faculties.map { SelectOption(it.id, it.name) },
            selectedId = state.facultyId,
            onSelected = viewModel::onFacultyChanged,
            enabled = !busy && state.faculties.isNotEmpty(),
        )

        SelectField(
            label = "Bölüm",
            options = selectedFaculty?.departments.orEmpty().map { SelectOption(it.id, it.name) },
            selectedId = state.departmentId,
            onSelected = viewModel::onDepartmentChanged,
            enabled = !busy && selectedFaculty != null,
            errorText = fieldErrors[RegisterUiState.Field.DEPARTMENT],
        )

        OutlinedTextField(
            value = state.firstName,
            onValueChange = viewModel::onFirstNameChanged,
            label = { Text("Ad") },
            singleLine = true,
            enabled = !busy,
            isError = fieldErrors[RegisterUiState.Field.FIRST_NAME] != null,
            supportingText = fieldErrors[RegisterUiState.Field.FIRST_NAME]?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.lastName,
            onValueChange = viewModel::onLastNameChanged,
            label = { Text("Soyad") },
            singleLine = true,
            enabled = !busy,
            isError = fieldErrors[RegisterUiState.Field.LAST_NAME] != null,
            supportingText = fieldErrors[RegisterUiState.Field.LAST_NAME]?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.studentNumber,
            onValueChange = viewModel::onStudentNumberChanged,
            label = { Text("Öğrenci numarası") },
            singleLine = true,
            enabled = !busy,
            isError = fieldErrors[RegisterUiState.Field.STUDENT_NUMBER] != null,
            supportingText = fieldErrors[RegisterUiState.Field.STUDENT_NUMBER]?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChanged,
            label = { Text("E-posta") },
            singleLine = true,
            enabled = !busy,
            isError = fieldErrors[RegisterUiState.Field.EMAIL] != null,
            supportingText = fieldErrors[RegisterUiState.Field.EMAIL]?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChanged,
            label = { Text("Şifre") },
            singleLine = true,
            enabled = !busy,
            isError = fieldErrors[RegisterUiState.Field.PASSWORD] != null,
            supportingText = fieldErrors[RegisterUiState.Field.PASSWORD]?.let { { Text(it) } },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth(),
        )

        state.errorMessage?.let { message ->
            Text(message, color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = viewModel::submit,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (busy) {
                CircularProgressIndicator(modifier = Modifier.padding(2.dp), strokeWidth = 2.dp)
            } else {
                Text("Kayıt ol")
            }
        }

        OutlinedButton(
            onClick = onLoginClick,
            enabled = !busy,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Zaten hesabın var mı? Giriş yap")
        }
    }
}
