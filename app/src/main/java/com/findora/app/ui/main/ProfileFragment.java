package com.findora.app.ui.main;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.firebase.FirebaseConfig;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.model.User;
import com.findora.app.ui.auth.LoginActivity;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.ui.profile.EditProfileActivity;
import com.findora.app.util.ImageUtils;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Profile tab displaying avatar, user name, email, phone number, location area,
 * report statistics (Lost, Found, Resolved, Total), Edit Profile launch, and logout.
 */
public class ProfileFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;

    private ImageView ivAvatar;
    private ImageView ivAvatarPlaceholder;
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

    private final ActivityResultLauncher<Intent> editProfileLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK) {
                    refreshData();
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).refreshAllTabs();
                    }
                }
            });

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

        ivAvatar = view.findViewById(R.id.ivProfileAvatar);
        ivAvatarPlaceholder = view.findViewById(R.id.ivProfileAvatarPlaceholder);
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

        view.findViewById(R.id.btnEditProfile).setOnClickListener(v ->
                editProfileLauncher.launch(new Intent(requireContext(), EditProfileActivity.class)));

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

        loadAvatar(user.getProfileImageUrl());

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

    private void loadAvatar(String imageData) {
        if (!ValidationUtils.isNotEmpty(imageData) || imageData.startsWith("http") || dbExecutor.isShutdown()) {
            ivAvatar.setImageDrawable(null);
            ivAvatar.setVisibility(View.GONE);
            ivAvatarPlaceholder.setVisibility(View.VISIBLE);
            return;
        }
        dbExecutor.execute(() -> {
            Bitmap bitmap = ImageUtils.base64ToBitmap(imageData);
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                if (bitmap != null) {
                    ivAvatar.setImageBitmap(bitmap);
                    ivAvatar.setVisibility(View.VISIBLE);
                    ivAvatarPlaceholder.setVisibility(View.GONE);
                } else {
                    ivAvatar.setVisibility(View.GONE);
                    ivAvatarPlaceholder.setVisibility(View.VISIBLE);
                }
            });
        });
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
