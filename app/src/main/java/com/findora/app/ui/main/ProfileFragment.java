package com.findora.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.findora.app.MainActivity;
import com.findora.app.R;
import com.findora.app.data.firebase.FirebaseAuthManager;
import com.findora.app.data.firebase.FirebaseConfig;
import com.findora.app.data.repository.ReportRepository;
import com.findora.app.model.ItemReport;
import com.findora.app.ui.auth.LoginActivity;
import com.findora.app.ui.common.FindoraAlertDialog;
import com.findora.app.util.SessionManager;
import com.findora.app.util.ValidationUtils;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Profile tab displaying signed-in user information, personal report stats, and sign-out action.
 */
public class ProfileFragment extends Fragment {

    private final ExecutorService dbExecutor = Executors.newSingleThreadExecutor();

    private SessionManager sessionManager;
    private ReportRepository reportRepository;

    private TextView tvName;
    private TextView tvEmail;
    private TextView tvPhone;
    private TextView tvArea;
    private TextView tvBackend;
    private TextView tvLostCount;
    private TextView tvFoundCount;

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

        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        tvArea = view.findViewById(R.id.tvProfileArea);
        tvBackend = view.findViewById(R.id.tvProfileBackend);
        tvLostCount = view.findViewById(R.id.tvProfileLostCount);
        tvFoundCount = view.findViewById(R.id.tvProfileFoundCount);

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
        String name = sessionManager.getUserName();
        String email = sessionManager.getUserEmail();
        String phone = sessionManager.getUserPhone();
        String area = sessionManager.getUserLocation();
        String notSet = getString(R.string.profile_not_set);

        tvName.setText(ValidationUtils.isNotEmpty(name) ? name : getString(R.string.app_name));
        tvEmail.setText(ValidationUtils.isNotEmpty(email) ? email : notSet);
        tvPhone.setText(ValidationUtils.isNotEmpty(phone) ? phone : notSet);
        tvArea.setText(ValidationUtils.isNotEmpty(area) ? area : notSet);
        tvBackend.setText(FirebaseConfig.isFirebaseAvailable(requireContext())
                ? R.string.splash_mode_cloud
                : R.string.splash_mode_demo);

        String userId = sessionManager.getUserId();
        if (!ValidationUtils.isNotEmpty(userId) || dbExecutor.isShutdown()) {
            tvLostCount.setText("0");
            tvFoundCount.setText("0");
            return;
        }

        dbExecutor.execute(() -> {
            List<ItemReport> mine = reportRepository.getReportsByUser(userId);
            int lost = 0;
            int found = 0;
            for (ItemReport r : mine) {
                if (r.isLost()) lost++;
                else found++;
            }
            int finalLost = lost;
            int finalFound = found;
            if (getActivity() == null) {
                return;
            }
            requireActivity().runOnUiThread(() -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                tvLostCount.setText(String.valueOf(finalLost));
                tvFoundCount.setText(String.valueOf(finalFound));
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
