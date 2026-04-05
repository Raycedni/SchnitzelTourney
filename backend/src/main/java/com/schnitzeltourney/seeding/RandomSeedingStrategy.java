package com.schnitzeltourney.seeding;

import com.schnitzeltourney.entity.SeedingStrategy;
import com.schnitzeltourney.entity.Tournament;
import com.schnitzeltourney.entity.TournamentParticipant;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class RandomSeedingStrategy implements SeedingStrategyInterface {

    @Override
    public SeedingStrategy getType() {
        return SeedingStrategy.RANDOM;
    }

    @Override
    public List<TournamentParticipant> seed(List<TournamentParticipant> participants, Tournament tournament) {
        List<TournamentParticipant> shuffled = new ArrayList<>(participants);
        Collections.shuffle(shuffled);

        for (int i = 0; i < shuffled.size(); i++) {
            shuffled.get(i).setSeedPosition(i + 1);
        }

        return shuffled;
    }
}
