package com.businesspro.platform.utils

import java.util.regex.Pattern

object ValidationUtils {

    private val EMAIL_PATTERN = Pattern.compile(
        "[a-zA-Z0-9\\+\\.\\_\\%\\-\\+]{1,256}" +
                "\\@" +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}" +
                "(" +
                "\\." +
                "[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25}" +
                ")+"
    )

    private val PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{10,15}\$"
    )

    private val PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!])(?=\\S+$).{8,}\$"
    )

    fun validateEmail(email: String): Boolean {
        return EMAIL_PATTERN.matcher(email).matches()
    }

    fun validatePhone(phone: String): Boolean {
        // Удаляем все нецифровые символы, кроме +
        val cleanedPhone = phone.replace("[^+0-9]".toRegex(), "")
        return PHONE_PATTERN.matcher(cleanedPhone).matches()
    }

    fun validatePassword(password: String): Boolean {
        return PASSWORD_PATTERN.matcher(password).matches()
    }

    fun validateNotEmpty(value: String): Boolean {
        return value.isNotBlank()
    }

    fun validateMinLength(value: String, minLength: Int): Boolean {
        return value.length >= minLength
    }

    fun validateMaxLength(value: String, maxLength: Int): Boolean {
        return value.length <= maxLength
    }

    fun validateName(name: String): Boolean {
        return name.matches("[а-яА-ЯёЁa-zA-Z\\s]{2,50}".toRegex())
    }

    fun validateCompanyName(name: String): Boolean {
        return name.length in 2..100
    }

    fun validateInviteCode(code: String): Boolean {
        return code.matches("BP-[A-Z0-9]{4}-[A-Z0-9]{4}".toRegex())
    }

    fun validateUrl(url: String): Boolean {
        return url.matches("^(https?://)?([\\w-]+\\.)+[\\w-]+(/[\\w-./?%&=]*)?\$".toRegex())
    }

    fun getEmailErrorMessage(email: String): String {
        return when {
            email.isBlank() -> "Email обязателен"
            !validateEmail(email) -> "Некорректный email"
            else -> ""
        }
    }

    fun getPhoneErrorMessage(phone: String): String {
        return when {
            phone.isBlank() -> "Телефон обязателен"
            !validatePhone(phone) -> "Некорректный телефон"
            else -> ""
        }
    }

    fun getPasswordErrorMessage(password: String): String {
        return when {
            password.isBlank() -> "Пароль обязателен"
            password.length < 8 -> "Минимум 8 символов"
            !password.contains(Regex("[0-9]")) -> "Должна быть хотя бы одна цифра"
            !password.contains(Regex("[a-z]")) -> "Должна быть хотя бы одна строчная буква"
            !password.contains(Regex("[A-Z]")) -> "Должна быть хотя бы одна заглавная буква"
            !password.contains(Regex("[@#$%^&+=!]")) -> "Должен быть хотя бы один специальный символ"
            else -> ""
        }
    }
}

// Extension функции для удобства
fun String.isValidEmail(): Boolean = ValidationUtils.validateEmail(this)
fun String.isValidPhone(): Boolean = ValidationUtils.validatePhone(this)
fun String.isValidPassword(): Boolean = ValidationUtils.validatePassword(this)
fun String.isNotEmptyOrBlank(): Boolean = ValidationUtils.validateNotEmpty(this)
fun String.meetsMinLength(min: Int): Boolean = ValidationUtils.validateMinLength(this, min)
fun String.meetsMaxLength(max: Int): Boolean = ValidationUtils.validateMaxLength(this, max)
fun String.isValidName(): Boolean = ValidationUtils.validateName(this)
fun String.isValidCompanyName(): Boolean = ValidationUtils.validateCompanyName(this)
fun String.isValidInviteCode(): Boolean = ValidationUtils.validateInviteCode(this)
fun String.isValidUrl(): Boolean = ValidationUtils.validateUrl(this)