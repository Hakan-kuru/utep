package com.hakankuru.utep_android.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.hakankuru.utep_android.ui.components.AppCard
import com.hakankuru.utep_android.ui.components.BannerTone
import com.hakankuru.utep_android.ui.components.MessageBanner
import com.hakankuru.utep_android.ui.components.SectionTitle
import com.hakankuru.utep_android.ui.components.SelectField
import com.hakankuru.utep_android.ui.components.SelectOption
import com.hakankuru.utep_android.ui.components.UtepScreen
import com.hakankuru.utep_android.ui.theme.Spacing

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onLoginClick: () -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val fieldErrors = state.fieldErrors
    val busy = state.isLoading
    val selectedFaculty = state.faculties.firstOrNull { it.id == state.facultyId }

    UtepScreen(
        title = "Hesap oluştur",
        subtitle = "Öğrenci bilgilerinizle kaydolun",
    ) {
        SectionTitle("Okul")
        AppCard {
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
                value = state.studentNumber,
                onValueChange = viewModel::onStudentNumberChanged,
                label = { Text("Öğrenci numarası") },
                singleLine = true,
                enabled = !busy,
                isError = fieldErrors[RegisterUiState.Field.STUDENT_NUMBER] != null,
                supportingText = fieldErrors[RegisterUiState.Field.STUDENT_NUMBER]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        SectionTitle("Kişisel bilgiler")
        AppCard {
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
        }

        SectionTitle("Hesap")
        AppCard {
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
        }

        state.errorMessage?.let { MessageBanner(it, BannerTone.ERROR) }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Button(
                onClick = viewModel::submit,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (busy) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Kayıt ol")
                }
            }
            OutlinedButton(
                onClick = onLoginClick,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Text("Zaten hesabın var mı? Giriş yap")
            }
        }
    }
}
