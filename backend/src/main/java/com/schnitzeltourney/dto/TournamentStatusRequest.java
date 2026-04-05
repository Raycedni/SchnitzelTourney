package com.schnitzeltourney.dto;

import com.schnitzeltourney.entity.TournamentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TournamentStatusRequest {

    @NotNull
    private TournamentStatus status;
}
