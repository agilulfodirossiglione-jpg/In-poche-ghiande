package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ProgressRepository
import com.example.domain.CurriculumCatalog
import com.example.habits.AvatarPurchaseResult
import com.example.habits.BoostPurchaseResult
import com.example.habits.ExtraUnitPurchaseResult
import com.example.habits.HabitState
import com.example.habits.HabitStore
import com.example.ui.components.EditorialBrandHeader
import com.example.ui.components.avatarDrawableRes
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.ForestGreen
import com.example.ui.theme.ForestGreenContainer
import com.example.ui.theme.GoldenOchre
import com.example.ui.theme.GoldenOchreSoft
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LocalWoodlandColors
import com.example.ui.theme.MonoMetricLarge
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.ParchmentTonal
import com.example.ui.theme.SkySlate
import com.example.ui.theme.SkySlateSoft
import com.example.ui.theme.TerracottaCopper
import com.example.ui.theme.TerracottaSoft
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EmporioUiState(
  val totalXp: Int = 0,
  val selectedAvatarId: Int = 1,
  val habitState: HabitState = HabitState(),
)

class EmporioViewModel(
  private val repository: ProgressRepository,
  private val habitStore: HabitStore,
) : ViewModel() {

  val uiState: StateFlow<EmporioUiState> =
    combine(repository.userStats, habitStore.state) { stats, habits ->
        EmporioUiState(
          totalXp = stats.totalXp,
          selectedAvatarId = stats.selectedAvatarId,
          habitState = habits,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EmporioUiState(habitState = habitStore.state.value),
      )

  fun refresh() {
    habitStore.refreshForToday()
  }

  fun buyExtraUnit(): ExtraUnitPurchaseResult {
    return habitStore.buyExtraUnit(uiState.value.totalXp)
  }

  fun buyXpBoost(): BoostPurchaseResult {
    return habitStore.buyXpBoost()
  }

  fun buyShield(): Boolean {
    return habitStore.buyExtraShield()
  }

  fun buyAndEquipAvatar(avatarId: Int): AvatarPurchaseResult {
    val result = habitStore.buyStoreAvatar(avatarId)
    if (result == AvatarPurchaseResult.SUCCESS || result == AvatarPurchaseResult.ALREADY_OWNED) {
      viewModelScope.launch { repository.selectAvatar(avatarId) }
    }
    return result
  }

  fun equipAvatar(avatarId: Int) {
    viewModelScope.launch { repository.selectAvatar(avatarId) }
  }
}

private data class MarketplaceTileModel(
  val id: String,
  val categoryBadge: String,
  val title: String,
  val subtitle: String,
  val priceLabel: String,
  val buttonColor: Color,
  val buttonTextColor: Color,
  val borderColor: Color,
  val surfaceColor: Color,
  val icon: ImageVector? = null,
  val iconTint: Color = BarkBrown,
  val iconBg: Color = GoldenOchreSoft,
  val avatarDrawableResId: Int? = null,
  val isEquippedBadge: Boolean = false,
  val buttonEnabled: Boolean = true,
  val testTag: String,
  val onClick: () -> Unit,
)

private fun formatBoostRemaining(remainingMillis: Long): String {
  val totalMinutes = (remainingMillis / 60_000L).coerceAtLeast(1L)
  val hours = totalMinutes / 60L
  val minutes = totalMinutes % 60L
  return if (hours > 0L) "${hours}h ${minutes}m" else "${minutes}m"
}

@Composable
fun EmporioScreen(
  viewModel: EmporioViewModel,
  onNavigateToTrail: () -> Unit,
  onNavigateToHabits: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val woodland = LocalWoodlandColors.current
  val lifecycleOwner = LocalLifecycleOwner.current

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val habits = state.habitState
  val surfaceDefault = MaterialTheme.colorScheme.surface

  val marketplaceItems: List<MarketplaceTileModel> =
    remember(state, woodland, surfaceDefault) {
      buildList {
        // 1. Unità 5 Extra
        val unitUnlocked = habits.extraUnitUnlocked
        val hasXp = state.totalXp >= habits.extraUnitRequiredXp
        val hasCoinsForUnit = habits.acornCoins >= habits.extraUnitCostCoins
        val canUnlockUnit = !unitUnlocked && hasXp && hasCoinsForUnit
        add(
          MarketplaceTileModel(
            id = "extra_unit_5",
            categoryBadge = if (unitUnlocked) "SBLOCCATA" else "UNITÀ EXTRA",
            title = "Unità 5 · Rischi",
            subtitle =
              if (unitUnlocked) "Pronta nel Percorso per i nuovi moduli"
              else "Richiede ${habits.extraUnitRequiredXp} XP (${state.totalXp}/${habits.extraUnitRequiredXp})",
            priceLabel =
              when {
                unitUnlocked -> "Apri nel Percorso"
                else -> "${habits.extraUnitCostCoins} Ghiande"
              },
            buttonColor =
              when {
                unitUnlocked -> ForestGreen
                canUnlockUnit -> ForestGreen
                else -> ParchmentTonal
              },
            buttonTextColor = if (unitUnlocked || canUnlockUnit) Color.White else InkMuted,
            borderColor = if (unitUnlocked) ForestGreen else GoldenOchre,
            surfaceColor = if (unitUnlocked) ForestGreenContainer.copy(alpha = 0.4f) else surfaceDefault,
            icon = if (unitUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
            iconTint = if (unitUnlocked) Color.White else TerracottaCopper,
            iconBg = if (unitUnlocked) ForestGreen else GoldenOchreSoft,
            avatarDrawableResId = R.drawable.img_bosco_rischi,
            testTag = if (unitUnlocked) "emporio_open_unlocked_unit" else "emporio_buy_extra_unit",
            onClick = {
              if (unitUnlocked) {
                onNavigateToTrail()
              } else {
                when (viewModel.buyExtraUnit()) {
                  ExtraUnitPurchaseResult.SUCCESS ->
                    scope.launch {
                      snackbarHostState.showSnackbar("Unità 5 sbloccata nel Percorso!")
                    }
                  ExtraUnitPurchaseResult.INSUFFICIENT_XP ->
                    scope.launch {
                      snackbarHostState.showSnackbar(
                        "Servono almeno ${habits.extraUnitRequiredXp} XP sul sentiero (${state.totalXp}/${habits.extraUnitRequiredXp})."
                      )
                    }
                  ExtraUnitPurchaseResult.INSUFFICIENT_COINS ->
                    scope.launch {
                      snackbarHostState.showSnackbar(
                        "Servono ${habits.extraUnitCostCoins} Ghiande d'Oro."
                      )
                    }
                  ExtraUnitPurchaseResult.ALREADY_UNLOCKED -> onNavigateToTrail()
                }
              }
            },
          )
        )

        // 2. Boost 2x XP (24h)
        val boostActive = habits.isXpBoostActive
        val canAffordBoost = !boostActive && habits.acornCoins >= habits.xpBoostCostCoins
        add(
          MarketplaceTileModel(
            id = "xp_boost",
            categoryBadge = if (boostActive) "ATTIVO" else "POTENZIAMENTO",
            title = "Boost 2x XP",
            subtitle =
              if (boostActive) "Scade tra ${formatBoostRemaining(habits.xpBoostRemainingMillis)}"
              else "Raddoppia gli XP per 24 ore",
            priceLabel = if (boostActive) "Già attivo" else "${habits.xpBoostCostCoins} Ghiande",
            buttonColor =
              when {
                boostActive -> GoldenOchreSoft
                canAffordBoost -> TerracottaCopper
                else -> ParchmentTonal
              },
            buttonTextColor =
              when {
                boostActive -> BarkBrown
                canAffordBoost -> Color.White
                else -> InkMuted
              },
            borderColor = if (boostActive) GoldenOchre else woodland.cardBorder,
            surfaceColor = surfaceDefault,
            icon = Icons.Filled.Bolt,
            iconTint = TerracottaCopper,
            iconBg = TerracottaSoft,
            buttonEnabled = !boostActive,
            testTag = "emporio_buy_xp_boost",
            onClick = {
              when (viewModel.buyXpBoost()) {
                BoostPurchaseResult.SUCCESS ->
                  scope.launch { snackbarHostState.showSnackbar("Boost 2x XP attivo per 24 ore!") }
                BoostPurchaseResult.INSUFFICIENT_COINS ->
                  scope.launch {
                    snackbarHostState.showSnackbar(
                      "Servono ${habits.xpBoostCostCoins} Ghiande d'Oro per il Boost 2x XP."
                    )
                  }
                BoostPurchaseResult.ALREADY_ACTIVE ->
                  scope.launch { snackbarHostState.showSnackbar("Il Boost 2x XP è già attivo!") }
              }
            },
          )
        )

        // 3. Ghianda Scudo
        val shieldFull = habits.shieldCount >= habits.maxShields
        val canAffordShield = !shieldFull && habits.acornCoins >= habits.shieldCostCoins
        add(
          MarketplaceTileModel(
            id = "shield",
            categoryBadge = "SCORTA ${habits.shieldCount}/${habits.maxShields}",
            title = "Ghianda Scudo",
            subtitle = "Salva la tua serie se salti un giorno",
            priceLabel = if (shieldFull) "Scorta piena" else "${habits.shieldCostCoins} Ghiande",
            buttonColor =
              when {
                shieldFull -> SkySlateSoft
                canAffordShield -> SkySlate
                else -> ParchmentTonal
              },
            buttonTextColor =
              when {
                shieldFull -> SkySlate
                canAffordShield -> Color.White
                else -> InkMuted
              },
            borderColor = woodland.cardBorder,
            surfaceColor = surfaceDefault,
            icon = Icons.Filled.Shield,
            iconTint = SkySlate,
            iconBg = SkySlateSoft,
            buttonEnabled = !shieldFull,
            testTag = "emporio_buy_shield",
            onClick = {
              if (viewModel.buyShield()) {
                scope.launch { snackbarHostState.showSnackbar("Ghianda Scudo aggiunta alla scorta!") }
              } else {
                scope.launch {
                  snackbarHostState.showSnackbar("Servono ${habits.shieldCostCoins} Ghiande d'Oro.")
                }
              }
            },
          )
        )

        // 4..6 Exclusive Squirrel Avatars
        CurriculumCatalog.storeAvatars.forEach { avatar ->
          val isOwned = avatar.id in habits.ownedStoreAvatarIds
          val isEquipped = avatar.id == state.selectedAvatarId
          val canAfford = habits.acornCoins >= avatar.priceCoins
          add(
            MarketplaceTileModel(
              id = "avatar_${avatar.id}",
              categoryBadge =
                when {
                  isEquipped -> "IN USO"
                  isOwned -> "POSSEDUTA"
                  else -> "ICONA"
                },
              title = avatar.title,
              subtitle = avatar.subtitle,
              priceLabel =
                when {
                  isEquipped -> "In uso ✓"
                  isOwned -> "Indossa"
                  else -> "${avatar.priceCoins} Ghiande"
                },
              buttonColor =
                when {
                  isEquipped -> ForestGreenContainer
                  isOwned -> ForestGreen
                  canAfford -> GoldenOchre
                  else -> ParchmentTonal
                },
              buttonTextColor =
                when {
                  isEquipped -> ForestGreen
                  isOwned || canAfford -> Color.White
                  else -> InkMuted
                },
              borderColor = if (isEquipped) ForestGreen else woodland.cardBorder,
              surfaceColor =
                if (isEquipped) ForestGreenContainer.copy(alpha = 0.4f) else surfaceDefault,
              avatarDrawableResId = avatarDrawableRes(avatar.id),
              isEquippedBadge = isEquipped,
              testTag = "emporio_avatar_btn_${avatar.id}",
              onClick = {
                if (isOwned) {
                  viewModel.equipAvatar(avatar.id)
                  scope.launch {
                    snackbarHostState.showSnackbar("«${avatar.title}» equipaggiata sul profilo!")
                  }
                } else {
                  when (viewModel.buyAndEquipAvatar(avatar.id)) {
                    AvatarPurchaseResult.SUCCESS ->
                      scope.launch {
                        snackbarHostState.showSnackbar("«${avatar.title}» sbloccata e indossata!")
                      }
                    AvatarPurchaseResult.INSUFFICIENT_COINS ->
                      scope.launch {
                        snackbarHostState.showSnackbar(
                          "Servono ${avatar.priceCoins} Ghiande d'Oro per «${avatar.title}»."
                        )
                      }
                    AvatarPurchaseResult.ALREADY_OWNED -> viewModel.equipAvatar(avatar.id)
                    AvatarPurchaseResult.UNKNOWN_AVATAR -> Unit
                  }
                }
              },
            )
          )
        }
      }
    }

  val rows = remember(marketplaceItems) { marketplaceItems.chunked(2) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      EditorialBrandHeader(
        subtitle = "EMPORIO DEL BOSCO",
        badgeText = "${habits.acornCoins} Ghiande",
      )

      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
      ) {
        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            EmporioWalletStrip(
              state = state,
              onOpenMissions = onNavigateToHabits,
            )
          }

          items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
            Row(
              modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              pair.forEach { tile ->
                MarketplaceProductTile(
                  model = tile,
                  modifier = Modifier.weight(1f).fillMaxHeight(),
                )
              }
              if (pair.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }

          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      }
    }
  }
}

@Composable
private fun EmporioWalletStrip(
  state: EmporioUiState,
  onOpenMissions: () -> Unit,
) {
  val woodland = LocalWoodlandColors.current
  val habits = state.habitState
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, woodland.cardBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.weight(1f).padding(end = 8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = GoldenOchreSoft,
            modifier = Modifier.size(42.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Storefront,
                contentDescription = null,
                tint = TerracottaCopper,
                modifier = Modifier.size(21.dp),
              )
            }
          }
          Column {
            Text(
              text = "${habits.acornCoins} Ghiande d'Oro",
              style = MaterialTheme.typography.titleMedium,
              color = BarkBrown,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("emporio_coins_balance"),
            )
            Text(
              text = "${state.totalXp} XP sul sentiero",
              style = MaterialTheme.typography.bodySmall,
              color = InkMuted,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        OutlinedButton(
          onClick = onOpenMissions,
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, woodland.cardBorder),
          contentPadding = PaddingValues(horizontal = 14.dp),
          modifier = Modifier.heightIn(min = 48.dp).testTag("emporio_open_missions"),
        ) {
          Icon(
            imageVector = Icons.Filled.Savings,
            contentDescription = null,
            tint = ForestGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Missioni",
            style = MaterialTheme.typography.labelMedium,
            color = ForestGreen,
            maxLines = 1,
            softWrap = false,
          )
        }
      }

      if (habits.isXpBoostActive) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = GoldenOchreSoft,
          border = BorderStroke(1.dp, GoldenOchre),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Bolt,
              contentDescription = null,
              tint = TerracottaCopper,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = "Boost 2x XP attivo (${formatBoostRemaining(habits.xpBoostRemainingMillis)})",
              style = MaterialTheme.typography.labelMedium,
              color = BarkBrown,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MarketplaceProductTile(
  model: MarketplaceTileModel,
  modifier: Modifier = Modifier,
) {
  val woodland = LocalWoodlandColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = model.surfaceColor,
    border = BorderStroke(1.2.dp, model.borderColor),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = ParchmentTonal,
        ) {
          Text(
            text = model.categoryBadge,
            style = MaterialTheme.typography.labelSmall,
            color = BarkBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }

        // Showcase Artwork / Icon Box
        Box(contentAlignment = Alignment.TopEnd) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = if (model.avatarDrawableResId != null) woodland.illustrationCanvas else model.iconBg,
            border = BorderStroke(1.dp, woodland.cardBorder),
            modifier = Modifier.size(92.dp),
          ) {
            if (model.avatarDrawableResId != null) {
              Image(
                painter = painterResource(id = model.avatarDrawableResId),
                contentDescription = model.title,
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)),
                contentScale = ContentScale.Crop,
              )
            } else if (model.icon != null) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = model.icon,
                  contentDescription = model.title,
                  tint = model.iconTint,
                  modifier = Modifier.size(42.dp),
                )
              }
            }
          }

          if (model.isEquippedBadge) {
            Surface(
              shape = CircleShape,
              color = ForestGreen,
              modifier = Modifier.padding(4.dp).size(20.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Filled.Check,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(12.dp),
                )
              }
            }
          }
        }

        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
          Text(
            text = model.title,
            style = MaterialTheme.typography.titleSmall,
            color = BarkBrown,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = model.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Button(
        onClick = model.onClick,
        enabled = model.buttonEnabled,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = model.buttonColor,
            contentColor = model.buttonTextColor,
            disabledContainerColor = model.buttonColor,
            disabledContentColor = model.buttonTextColor,
          ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag(model.testTag),
      ) {
        Text(
          text = model.priceLabel,
          style = MonoMetricMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
