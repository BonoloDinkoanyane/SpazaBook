package com.example.spazabook.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.spazabook.R
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.databinding.DialogEditProfileBinding
import com.example.spazabook.databinding.FragmentSettingsBinding
import com.example.spazabook.repository.ShopProfileRepository
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.spazabook.ui.showComingSoon
import com.example.spazabook.ui.viewModel.ShopProfileViewModel
import com.example.spazabook.ui.viewModel.ShopProfileViewModelFactory
import androidx.lifecycle.lifecycleScope
import com.example.spazabook.ui.utils.BiometricHelper
import com.example.spazabook.ui.utils.LocaleManager
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private var selectedLanguage = 0

    private val profileViewModel: ShopProfileViewModel by viewModels {
        ShopProfileViewModelFactory(
            requireContext()
            )
    }
    private val prefs by lazy {
        requireContext().getSharedPreferences(
            "security",
            Context.MODE_PRIVATE
        )
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        profileViewModel.loadProfile()

        observeProfile()

        setUpLanguageCards()

        binding.editProfileButton.setOnClickListener {
            showEditProfileDialog()
        }
        binding.switchBiometric.isChecked =
            prefs.getBoolean(
                "biometric_enabled",
                false
            )

        binding.switchRequireBiometric.isChecked =
            prefs.getBoolean(
                "biometric_required",
                false
            )
        binding.switchRequireBiometric.setOnCheckedChangeListener { _, enabled ->

            if (
                enabled &&
                !prefs.getBoolean(
                    "biometric_enabled",
                    false
                )
            ) {

                Toast.makeText(
                    requireContext(),
                    "Enable biometrics first",
                    Toast.LENGTH_SHORT
                ).show()

                binding.switchRequireBiometric.isChecked = false
                return@setOnCheckedChangeListener
            }

            prefs.edit()
                .putBoolean(
                    "biometric_required",
                    enabled
                )
                .apply()
        }
        binding.switchBiometric.setOnCheckedChangeListener { _, enabled ->

            if (enabled) {

                BiometricHelper.authenticate(
                    requireActivity()
                ) {

                    prefs.edit()
                        .putBoolean(
                            "biometric_enabled",
                            true
                        )
                        .apply()

                    Toast.makeText(
                        requireContext(),
                        "Biometric login enabled",
                        Toast.LENGTH_SHORT
                    ).show()
                }

            } else {

                prefs.edit()
                    .putBoolean(
                        "biometric_required",
                        false
                    )
                    .apply()

                binding.switchRequireBiometric.isChecked = false


                Toast.makeText(
                    requireContext(),
                    "Biometric login disabled",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        binding.exportRow.setOnClickListener {
            requireContext().showComingSoon(
                R.string.coming_soon_export
            )
        }
        
        // Notifications setup
        val notifPrefs = requireContext().getSharedPreferences("settings_prefs", Context.MODE_PRIVATE)
        binding.notifyCreditSwitch.isChecked = notifPrefs.getBoolean("notify_credit", true)
        binding.notifyStockSwitch.isChecked = notifPrefs.getBoolean("notify_stock", true)

        binding.notifyCreditSwitch.setOnCheckedChangeListener { _, isChecked ->
            notifPrefs.edit().putBoolean("notify_credit", isChecked).apply()
        }
        binding.notifyStockSwitch.setOnCheckedChangeListener { _, isChecked ->
            notifPrefs.edit().putBoolean("notify_stock", isChecked).apply()
        }
    }

    private fun setUpLanguageCards() {

        binding.langEnglishCard.setOnClickListener {
            selectedLanguage = 0
            selectLanguage(binding.langEnglishCard)
            LocaleManager.apply(0)
        }

        binding.langZuluCard.setOnClickListener {
            selectedLanguage = 1
            selectLanguage(binding.langZuluCard)
            LocaleManager.apply(1)
        }

        binding.langAfrikaansCard.setOnClickListener {
            selectedLanguage = 2
            selectLanguage(binding.langAfrikaansCard)
            LocaleManager.apply(2)
        }
    }
    private fun selectLanguage(selected: MaterialCardView) {
        val cardRadios = mapOf(
            binding.langEnglishCard to binding.langEnglishRadio,
            binding.langZuluCard to binding.langZuluRadio,
            binding.langAfrikaansCard to binding.langAfrikaansRadio,
        )
        val accent = ContextCompat.getColor(requireContext(), R.color.accent_purple)
        val transparent = ContextCompat.getColor(requireContext(), android.R.color.transparent)

        cardRadios.forEach { (card, radio) ->
            val isSelected = card == selected
            radio.isChecked = isSelected
            card.strokeColor = if (isSelected) accent else transparent
        }
        // TODO: apply real locale change (teammate — localisation)
    }

    private fun showEditProfileDialog() {

        val profile =
            profileViewModel.profile.value ?: return

        val builder = MaterialAlertDialogBuilder(
            requireContext(),
            R.style.ThemeOverlay_SpazaBook_Dialog
        )

        val dialogBinding =
            DialogEditProfileBinding.inflate(
                LayoutInflater.from(builder.context)
            )

        dialogBinding.editOwnerName.setText(
            profile.ownerName
        )

        dialogBinding.editShopName.setText(
            profile.shopName ?: getString(R.string.default_shop_name)
        )

        dialogBinding.editOwnerPhone.setText(
            profile.ownerPhone ?: ""
        )

        builder
            .setTitle(getString(R.string.settings_edit_profile_title))
            .setView(dialogBinding.root)
            .setNegativeButton(
                R.string.action_cancel,
                null
            )
            .setPositiveButton(
                R.string.action_save
            ) { _, _ ->

                val ownerName =
                    dialogBinding.editOwnerName.text
                        ?.toString()
                        ?.trim()
                        .orEmpty()

                val shopName =
                    dialogBinding.editShopName.text
                        ?.toString()
                        ?.trim()
                        .orEmpty()

                val phone =
                    dialogBinding.editOwnerPhone.text
                        ?.toString()
                        ?.trim()
                        .orEmpty()

                if (ownerName.isBlank()) {
                    Toast.makeText(
                        requireContext(),
                        "Owner name is required",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                if (shopName.isBlank()) {
                    Toast.makeText(
                        requireContext(),
                        "Shop name is required",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                profileViewModel.updateProfile(
                    ownerName = ownerName,
                    shopName = shopName,
                    ownerPhone = phone,
                    language = selectedLanguage
                )

                binding.shopNameText.text = shopName
                binding.shopContactText.text = phone
            }
            .show()
    }

    private fun observeProfile() {

        viewLifecycleOwner.lifecycleScope.launch {

            profileViewModel.profile.collect { profile ->

                profile ?: return@collect

                binding.shopNameText.text =
                    profile.shopName ?: getString(R.string.default_shop_name)

                binding.shopContactText.text =
                    profile.ownerPhone ?: getString(R.string.default_no_phone)

                val initials =
                    (profile.ownerName ?: "new user")
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .mapNotNull { word ->
                            word.firstOrNull()?.uppercase()
                        }
                        .joinToString("")

                binding.shopInitials.text = initials

                selectedLanguage =
                    LocaleManager.currentIndex()

                when (selectedLanguage) {

                    0 -> selectLanguage(binding.langEnglishCard)

                    1 -> selectLanguage(binding.langZuluCard)

                    2 -> selectLanguage(binding.langAfrikaansCard)

                    else -> selectLanguage(binding.langEnglishCard)
                }
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}