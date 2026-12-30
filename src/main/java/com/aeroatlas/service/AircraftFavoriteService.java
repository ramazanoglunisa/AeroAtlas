
package com.aeroatlas.service;

import com.aeroatlas.entity.AppUser;
import com.aeroatlas.entity.Aircraft;
import com.aeroatlas.entity.AircraftFavorite;
import com.aeroatlas.entity.AircraftFavoriteId;

import com.aeroatlas.repository.AppUserRepository;
import com.aeroatlas.repository.AircraftRepository;
import com.aeroatlas.repository.AircraftFavoriteRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AircraftFavoriteService {

    private final AircraftFavoriteRepository favoriteRepository;
    private final AppUserRepository userRepository;
    private final AircraftRepository aircraftRepository;

    public AircraftFavoriteService(
            AircraftFavoriteRepository favoriteRepository,
            AppUserRepository userRepository,
            AircraftRepository aircraftRepository) {

        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
        this.aircraftRepository = aircraftRepository;
    }

    private AppUser getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Kullanıcı bulunamadı."));
    }

    @Transactional(readOnly = true)
    public List<AircraftFavorite> getFavorites(String email) {

        AppUser user = getUser(email);

        return favoriteRepository
                .findByUser_UserIdOrderByCreatedAtDesc(user.getUserId());
    }

    @Transactional(readOnly = true)
    public boolean isFavorite(String email, Integer aircraftId) {

        AppUser user = getUser(email);

        return favoriteRepository
                .existsByUser_UserIdAndAircraft_AircraftId(
                        user.getUserId(),
                        aircraftId
                );
    }

    @Transactional
    public boolean toggleFavorite(String email, Integer aircraftId) {

        AppUser user = getUser(email);

        Aircraft aircraft = aircraftRepository.findById(aircraftId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Uçak bulunamadı."));

        boolean exists = favoriteRepository
                .existsByUser_UserIdAndAircraft_AircraftId(
                        user.getUserId(),
                        aircraftId
                );

        if (exists) {

            favoriteRepository.deleteByUser_UserIdAndAircraft_AircraftId(
                    user.getUserId(),
                    aircraftId
            );

            return false;

        } else {

            AircraftFavorite favorite = new AircraftFavorite();

            favorite.setId(
                    new AircraftFavoriteId(
                            user.getUserId(),
                            aircraft.getAircraftId()
                    )
            );

            favorite.setUser(user);
            favorite.setAircraft(aircraft);

            favoriteRepository.save(favorite);

            return true;
        }
    }
}
