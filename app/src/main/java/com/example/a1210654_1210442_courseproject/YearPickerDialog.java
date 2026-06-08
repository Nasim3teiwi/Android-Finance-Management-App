package com.example.a1210654_1210442_courseproject;

import android.app.Dialog;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.NumberPicker;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import java.util.Calendar;

public class YearPickerDialog extends DialogFragment {
    private OnYearSetListener listener;
    private int initialYear = Calendar.getInstance().get(Calendar.YEAR);

    public interface OnYearSetListener {
        void onYearSet(int year);
    }

    public void setListener(OnYearSetListener listener) {
        this.listener = listener;
    }

    public void setInitialYear(int year) {
        this.initialYear = year;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_year_picker, null);
        final NumberPicker yearPicker = view.findViewById(R.id.yearPicker);
        int year = initialYear;
        yearPicker.setMinValue(1970);
        yearPicker.setMaxValue(2100);
        yearPicker.setValue(year);
        return new AlertDialog.Builder(getActivity())
                .setTitle("Select Year")
                .setView(view)
                .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (listener != null) {
                            listener.onYearSet(yearPicker.getValue());
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
    }
}
