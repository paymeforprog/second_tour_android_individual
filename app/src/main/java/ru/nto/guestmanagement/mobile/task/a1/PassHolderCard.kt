package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)
private const val RUSSIAN_ONE = 1
private const val RUSSIAN_FEW = 2
private const val RUSSIAN_MANY = 3

/**
 * A1. Карточка владельца: ФИО, организация, срок действия, лимит проходов.
 * Подробности и теги — в README.md и в техническом задании.
 */
@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )

            val organization = pass.visitor.organization
            if (!organization.isNullOrBlank()) {
                Text(
                    text = organization,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }

            Text(
                text = validPeriodText(pass.validFrom, pass.validTo),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )

            Text(
                text = entriesLimitText(pass.maxEntries),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

@Composable
private fun validPeriodText(from: LocalDateTime, to: LocalDateTime): String =
    if (from.toLocalDate() == to.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            from.format(dateFormatter),
            from.format(timeFormatter),
            to.format(timeFormatter),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            from.format(dateTimeFormatter),
            to.format(dateTimeFormatter),
        )
    }

@Composable
private fun entriesLimitText(maxEntries: Int): String =
    if (maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        when (entryWordForm(maxEntries)) {
            RUSSIAN_ONE -> stringResource(R.string.pass_entries_limit_one, maxEntries)
            RUSSIAN_FEW -> stringResource(R.string.pass_entries_limit_few, maxEntries)
            else -> stringResource(R.string.pass_entries_limit_many, maxEntries)
        }
    }

/** Форма слова «проход» по правилам задания, не зависящая от локали устройства. */
private fun entryWordForm(count: Int): Int {
    val lastTwo = count % 100
    val lastOne = count % 10
    return when {
        lastTwo in 11..14 -> RUSSIAN_MANY
        lastOne == 1 -> RUSSIAN_ONE
        lastOne in 2..4 -> RUSSIAN_FEW
        else -> RUSSIAN_MANY
    }
}
