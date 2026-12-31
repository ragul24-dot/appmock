package com.findora.app.ui.main;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.db.FindoraDao;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.firebase.FirebaseConfig;
import com.findora.app.data.firebase.FirestoreManager;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.model.User;
import com.findora.app.ui.auth.LoginActivity;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.common.FindoraInputHelper;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Profile tab displaying user name, email, phone number, location area,
 * report statistics (Lost, Found, Resolved, Total), edit profile dialog, and logout.
 */
public class ProfileFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;
    private FindoraDao dao;
    private FirestoreManager firestoreManager;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvEmailRow;
    private TextView tvBadge;
    private TextView tvPhone;
    private TextView tvArea;
    private TextView tvBackend;
    private TextView tvLostCount;
    private TextView tvFoundCount;
    private TextView tvResolvedCount;
    private TextView tvTotalCount;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        reportRepository = new ReportRepository(requireContext());
        dao = new FindoraDao(requireContext());
        firestoreManager = new FirestoreManager(requireContext());

        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvEmailRow = view.findViewById(R.id.tvProfileEmailRow);
        tvBadge = view.findViewById(R.id.tvProfileBadge);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        tvArea = view.findViewById(R.id.tvProfileArea);
        tvBackend = view.findViewById(R.id.tvProfileBackend);
        tvLostCount = view.findViewById(R.id.tvProfileLostCount);
        tvFoundCount = view.findViewById(R.id.tvProfileFoundCount);
        tvResolvedCount = view.findViewById(R.id.tvProfileResolvedCount);
        tvTotalCount = view.findViewById(R.id.tvProfileTotalCount);

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileDialog());

        view.findViewById(R.id.btnViewMyReports).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).switchToTab(R.id.nav_my_reports);
            }
        });

        view.findViewById(R.id.btnProfileSignOut).setOnClickListener(v -> confirmSignOut());

        refreshData();
    }

    public void refreshData() {
        if (!isAdded() || getView() == null) {
            return;
        }
        User user = sessionManager.getCurrentUser();
        String notSet = getString(R.string.profile_not_set);

        tvName.setText(ValidationUtils.isNotEmpty(user.getFullName()) ? user.getFullName() : getString(R.string.app_name));
        String displayEmail = ValidationUtils.isNotEmpty(user.getEmail()) ? user.getEmail() : notSet;
        tvEmail.setText(displayEmail);
        tvEmailRow.setText(displayEmail);
        tvBadge.setText(user.isVerified() ? R.string.profile_badge_verified : R.string.profile_badge_member);
        tvPhone.setText(ValidationUtils.isNotEmpty(user.getPhoneNumber()) ? user.getPhoneNumber() : notSet);
        tvArea.setText(ValidationUtils.isNotEmpty(user.getLocationArea()) ? user.getLocationArea() : notSet);
        tvBackend.setText(FirebaseConfig.isFirebaseAvailable(requireContext())
                ? R.string.splash_mode_cloud
                : R.string.splash_mode_demo);

        String userId = user.getUserId();
        if (!ValidationUtils.isNotEmpty(userId) || dbExecutor.isShutdown()) {
            tvLostCount.setText("0");
            tvFoundCount.setText("0");
            tvResolvedCount.setText("0");
            tvTotalCount.setText("0");
            return;
        }

        dbExecutor.execute(() -> {
            List<ItemReport> mine = reportRepository.getReportsByUser(userId);
            int lost = 0;
            int found = 0;
            int resolved = 0;
            for (ItemReport r : mine) {
                if (r.isLost()) lost++;
                else found++;
                if (r.isResolved()) resolved++;
            }
            int finalLost = lost;
            int finalFound = found;
            int finalResolved = resolved;
            int finalTotal = mine.size();
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                tvLostCount.setText(String.valueOf(finalLost));
                tvFoundCount.setText(String.valueOf(finalFound));
                tvResolvedCount.setText(String.valueOf(finalResolved));
                tvTotalCount.setText(String.valueOf(finalTotal));
            });
        });
    }

    private void showEditProfileDialog() {
        User current = sessionManager.getCurrentUser();
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);

        TextInputLayout tilName = content.findViewById(R.id.tilEditName);
        TextInputLayout tilPhone = content.findViewById(R.id.tilEditPhone);
        TextInputLayout tilArea = content.findViewById(R.id.tilEditArea);
        TextInputEditText etName = content.findViewById(R.id.etEditName);
        TextInputEditText etPhone = content.findViewById(R.id.etEditPhone);
        TextInputEditText etArea = content.findViewById(R.id.etEditArea);

        etName.setText(current.getFullName());
        etPhone.setText(current.getPhoneNumber());
        etArea.setText(current.getLocationArea());

        content.findViewById(R.id.btnEditCancel).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnEditSave).setOnClickListener(v -> {
            String newName = FindoraInputHelper.getTrimmedText(tilName);
            String newPhone = FindoraInputHelper.getTrimmedText(tilPhone);
            String newArea = FindoraInputHelper.getTrimmedText(tilArea);

            boolean valid = true;
            if (!ValidationUtils.hasMinLength(newName, 2)) {
                tilName.setError(getString(R.string.err_name_short));
                valid = false;
            } else {
                FindoraInputHelper.clearError(tilName);
            }
            if (ValidationUtils.isNotEmpty(newPhone) && !ValidationUtils.isValidPhone(newPhone)) {
                tilPhone.setError(getString(R.string.err_phone_invalid));
                valid = false;
            } else {
                FindoraInputHelper.clearError(tilPhone);
            }
            if (!valid) {
                return;
            }

            current.setFullName(newName);
            current.setPhoneNumber(newPhone);
            current.setLocationArea(newArea);

            dialog.dismiss();
            dbExecutor.execute(() -> {
                dao.updateUser(current);
                sessionManager.saveUserSession(current);
                firestoreManager.syncUserProfile(current, res -> {
                    if (getActivity() == null) return;
                    requireActivity().runOnUiThread(() -> {
                        if (!isAdded()) return;
                        refreshData();
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).refreshAllTabs();
                        }
                        FindoraAlertDialog.showInfo(
                                requireActivity(),
                                getString(R.string.dialog_edit_profile_title),
                                getString(R.string.profile_updated_msg)
                        );
                    });
                });
            });
        });

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private void confirmSignOut() {
        String account = ValidationUtils.isNotEmpty(sessionManager.getUserEmail())
                ? sessionManager.getUserEmail()
                : "your account";
        new FindoraAlertDialog.Builder(requireActivity())
                .setTitle(getString(R.string.home_logout_title))
                .setMessage(getString(R.string.home_logout_message, account))
                .setIcon(R.drawable.ic_logout, R.color.findora_danger, R.drawable.bg_icon_circle_purple)
                .setDestructive(true)
                .setNegativeButton(getString(R.string.dialog_cancel), null)
                .setPositiveButton(getString(R.string.btn_sign_out), () -> {
                    new FirebaseAuthManager(requireContext().getApplicationContext()).signOut();
                    Intent intent = new Intent(requireContext(), LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .show();
    }

    @Override
    public void onDestroy() {
        dbExecutor.shutdown();
        super.onDestroy();
    }
}
