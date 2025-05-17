package com.example.app_sellbooks;

import android.widget.EditText;

public class ValidatorUtils {

    public static boolean isEmpty(EditText editText) {
        return editText.getText().toString().trim().isEmpty();
    }

    public static boolean isNumeric(EditText editText) {
        try {
            Double.parseDouble(editText.getText().toString().trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isInteger(EditText editText) {
        try {
            Integer.parseInt(editText.getText().toString().trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
