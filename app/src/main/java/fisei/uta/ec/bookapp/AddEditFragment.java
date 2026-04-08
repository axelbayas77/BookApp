package fisei.uta.ec.bookapp;

import android.content.ContentValues;
import android.content.Context;
import androidx.loader.content.CursorLoader;
import androidx.loader.content.Loader;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;

import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.loader.app.LoaderManager;


import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import fisei.uta.ec.bookapp.data.DatabaseDescription;

public class AddEditFragment extends Fragment implements LoaderManager.LoaderCallbacks<Cursor> {

    public interface AddEditFragmentListener{
        void onAddEditComplete(Uri contactUri);
    }

    private static final int CONTACT_LOADER = 0;
    private AddEditFragmentListener listener;
    private Uri contactUri;
    private boolean addingNewContact = true;

    private TextInputLayout nameTextInputLayout;
    private TextInputLayout phoneTextInputLayout;
    private TextInputLayout emailTextInputLayout;
    private TextInputLayout streetTextInputLayout;
    private TextInputLayout cityTextInputLayout;
    private TextInputLayout stateTextInputLayout;
    private TextInputLayout zipTextInputLayout;
    private FloatingActionButton saveContactFAB;

    private CoordinatorLayout coordinatorLayout;


    @Override
    public void onAttach(Context context){
        super.onAttach(context);
        listener = (AddEditFragmentListener) context;
    }

    @Override
    public void onDetach(){
        super.onDetach();
        listener = null;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ){

        super.onCreateView(inflater, container, savedInstanceState);
        setHasOptionsMenu(true);

        View view = inflater.inflate(R.layout.fragment_add_edit, container, false);
        coordinatorLayout = view.findViewById(R.id.coordinator_layout);


        nameTextInputLayout = (TextInputLayout) view. findViewById(R.id.nameTextInputLayout);

        nameTextInputLayout. getEditText().addTextChangedListener(nameChangedListener);

        phoneTextInputLayout = (TextInputLayout) view.findViewById(R.id.phoneTextInputLayout);

        emailTextInputLayout = (TextInputLayout) view.findViewById(R.id.emailTextInputLayout);

        streetTextInputLayout = (TextInputLayout) view.findViewById(R.id.streetTextInputLayout);

        cityTextInputLayout = (TextInputLayout) view.findViewById(R.id.cityTextInputLayout);

        stateTextInputLayout = (TextInputLayout) view.findViewById(R.id.stateTextInputLayout);

        zipTextInputLayout = (TextInputLayout) view.findViewById(R.id.zipTextInputLayout);


        saveContactFAB = (FloatingActionButton) view.findViewById(R.id.saveFloatingActionButton);
        saveContactFAB.setOnClickListener(saveContactButtonClicked);
        updateSaveButtonFAB();

        Bundle arguments = getArguments();

        if (arguments != null){
            addingNewContact = false;
            contactUri = arguments.getParcelable(MainActivity.CONTACT_URI);

        }

        if (contactUri != null)
            LoaderManager.getInstance(this).initLoader(CONTACT_LOADER, null, this);
        return  view;
    }

    private final TextWatcher nameChangedListener = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {

        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            updateSaveButtonFAB();
        }

        @Override
        public void afterTextChanged(Editable s) {

        }
    };


    private void updateSaveButtonFAB(){
        String input = nameTextInputLayout.getEditText().getText().toString();
        String input1 = nameTextInputLayout.getEditText().getText().toString();
        String input2 = nameTextInputLayout.getEditText().getText().toString();
        String input3 = nameTextInputLayout.getEditText().getText().toString();
        String input4 = nameTextInputLayout.getEditText().getText().toString();
        String input5 = nameTextInputLayout.getEditText().getText().toString();


        if (input.trim().length() != 0)
            saveContactFAB.show();
        else
            saveContactFAB.hide();
    }

    private final View.OnClickListener saveContactButtonClicked =
            new View.OnClickListener(){
        @Override
                public void onClick(View v){
            ((InputMethodManager) getActivity().getSystemService(
                    Context.INPUT_METHOD_SERVICE
            )).hideSoftInputFromWindow(
                    getView().getWindowToken(), 0
            );
            saveContact();
        }
    };

    private void saveContact(){
        if (!validateInputs()) {
            return;
        }

        String name = getTrimmedText(nameTextInputLayout);
        String phone = getTrimmedText(phoneTextInputLayout);
        String email = getTrimmedText(emailTextInputLayout);
        String street = getTrimmedText(streetTextInputLayout);
        String city = getTrimmedText(cityTextInputLayout);
        String state = getTrimmedText(stateTextInputLayout);
        String zip = getTrimmedText(zipTextInputLayout);
        String cambios = getTrimmedText(nameTextInputLayout);
        String normalizado = getTrimmedText(phoneTextInputLayout);
        Stir

        ContentValues contentValues =  new ContentValues();
        contentValues.put(DatabaseDescription.Contact.COLUMN_NAME, name);
        contentValues.put(DatabaseDescription.Contact.COLUMN_PHONE, phone);
        contentValues.put(DatabaseDescription.Contact.COLUMN_EMAIL, email);
        contentValues.put(DatabaseDescription.Contact.COLUMN_STREET, street);
        contentValues.put(DatabaseDescription.Contact.COLUMN_CITY, city);
        contentValues.put(DatabaseDescription.Contact.COLUMN_STATE, state);
        contentValues.put(DatabaseDescription.Contact.COLUMN_ZIP, zip);

        if (addingNewContact){
            Uri newContactUri = getActivity().getContentResolver().insert(
                    DatabaseDescription.Contact.CONTENT_URI, contentValues
            );

            if(newContactUri != null){

                Snackbar.make(coordinatorLayout, R.string.contact_added, Snackbar.LENGTH_LONG).show();
                listener.onAddEditComplete(newContactUri);
            }
            else {
                Snackbar.make(coordinatorLayout, R.string.contact_not_added, Snackbar.LENGTH_LONG).show();
            }
        }
        else {
            int updateRows = getActivity().getContentResolver().update(
                    contactUri, contentValues, null, null
            );
            if (updateRows >0){
                listener.onAddEditComplete(contactUri);
                Snackbar.make(coordinatorLayout,
                        R.string.contact_updated, Snackbar.LENGTH_LONG).show();
            }
            else{
                Snackbar.make(coordinatorLayout,
                        R.string.contact_not_updated, Snackbar.LENGTH_LONG).show();
            }
        }
    }

    private boolean validateInputs() {
        clearInputErrors();

        boolean isValid = true;
        String name = getTrimmedText(nameTextInputLayout);
        String phone = getTrimmedText(phoneTextInputLayout);
        String email = getTrimmedText(emailTextInputLayout);
        String zip = getTrimmedText(zipTextInputLayout);

        if (name.isEmpty()) {
            nameTextInputLayout.setError(getString(R.string.error_name_required));
            isValid = false;
        }

        if (!phone.matches("\\d{10}")) {
            phoneTextInputLayout.setError(getString(R.string.error_phone_invalid));
            isValid = false;
        }

        if (!email.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailTextInputLayout.setError(getString(R.string.error_email_invalid));
            isValid = false;
        }

        if (!zip.matches("\\d{5}")) {
            zipTextInputLayout.setError(getString(R.string.error_zip_invalid));
            isValid = false;
        }

        return isValid;
    }

    private void clearInputErrors() {
        nameTextInputLayout.setError(null);
        phoneTextInputLayout.setError(null);
        emailTextInputLayout.setError(null);
        zipTextInputLayout.setError(null);
    }

    private String getTrimmedText(TextInputLayout textInputLayout) {
        return textInputLayout.getEditText().getText().toString().trim();
    }

    @Override
    public Loader<Cursor> onCreateLoader(int id, Bundle args){
        switch (id){
            case CONTACT_LOADER:
                return  new CursorLoader(getActivity(), contactUri, null, null, null, null);
            default:
                return null;
        }
    }

    @Override
    public void onLoadFinished(Loader<Cursor> loader, Cursor data){
        if (data != null && data.moveToFirst()){
            int nameIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_NAME);
            int phoneIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_PHONE);
            int emailIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_EMAIL);
            int streetIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STREET);
            int cityIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_CITY);
            int stateIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_STATE);
            int zipIndex = data.getColumnIndex(DatabaseDescription.Contact.COLUMN_ZIP);

            nameTextInputLayout.getEditText().setText(
                    data.getString(nameIndex)
            );
            phoneTextInputLayout.getEditText().setText(
                    data.getString(phoneIndex)
            );
            emailTextInputLayout.getEditText().setText(
                    data.getString(emailIndex)
            );
            streetTextInputLayout.getEditText().setText(
                    data.getString(streetIndex)
            );
            cityTextInputLayout.getEditText().setText(
                    data.getString(cityIndex)
            );
            stateTextInputLayout.getEditText().setText(
                    data.getString(stateIndex)
            );
            zipTextInputLayout.getEditText().setText(
                    data.getString(zipIndex)
            );

            updateSaveButtonFAB();
        }

    }

    @Override
    public void onLoaderReset(Loader<Cursor> loader){}


}
