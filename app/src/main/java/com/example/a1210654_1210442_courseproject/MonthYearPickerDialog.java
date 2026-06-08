package com.example.a1210654_1210442_courseproject;

import android.app.Dialog;
import android.os.Bundle;
import android.widget.NumberPicker;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.appcompat.app.AlertDialog;
import java.util.Calendar;

public class MonthYearPickerDialog extends DialogFragment {
    private OnDateSetListener listener;
    public interface OnDateSetListener {
        void onDateSet(int year, int month);
    }
    public void setListener(OnDateSetListener listener) {
        this.listener = listener;
    }
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);
        NumberPicker monthPicker = new NumberPicker(getContext());
        monthPicker.setMinValue(0);
        monthPicker.setMaxValue(11);
        String[] months = new java.text.DateFormatSymbols().getMonths();
        monthPicker.setDisplayedValues(months);
        monthPicker.setValue(month);
        NumberPicker yearPicker = new NumberPicker(getContext());
        yearPicker.setMinValue(year - 10);
        yearPicker.setMaxValue(year + 10);
        yearPicker.setValue(year);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(getContext());
        layout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        layout.addView(monthPicker);
        layout.addView(yearPicker);
        return new AlertDialog.Builder(requireContext())
            .setTitle("Select Month and Year")
            .setView(layout)
            .setPositiveButton("OK", (dialog, which) -> {
                if (listener != null) {
                    listener.onDateSet(yearPicker.getValue(), monthPicker.getValue());
                }
            })
            .setNegativeButton("Cancel", null)
            .create();
    }
}
