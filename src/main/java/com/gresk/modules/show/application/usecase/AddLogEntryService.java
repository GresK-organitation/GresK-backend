package com.gresk.modules.show.application.usecase;

import com.gresk.modules.show.application.command.AddLogEntryCommand;
import com.gresk.modules.show.application.port.in.AddLogEntryUseCase;
import com.gresk.modules.show.domain.model.Show;
import com.gresk.modules.show.domain.model.ShowLogEntry;
import com.gresk.modules.show.domain.port.out.ShowLogRepository;
import com.gresk.shared.domain.valueobject.AssetId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AddLogEntryService implements AddLogEntryUseCase {

    private final OwnedShows ownedShows;
    private final ShowLogRepository log;

    @Override
    public ShowLogEntry execute(AddLogEntryCommand command) {
        Show show = ownedShows.find(command.showId(), command.promoterId());
        List<AssetId> attachments = command.attachmentAssetIds() == null ? List.of()
                : command.attachmentAssetIds().stream().map(AssetId::of).toList();
        return log.save(ShowLogEntry.record(show.getId(), command.type(), command.actor(), command.description(),
                command.relatedParty(), attachments));
    }
}
