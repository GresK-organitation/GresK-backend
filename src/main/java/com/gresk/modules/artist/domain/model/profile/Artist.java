package com.gresk.modules.artist.domain.model.profile;

import com.gresk.shared.domain.MusicGenre;
import com.gresk.shared.domain.id.ArtistId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.AssetId;
import com.gresk.shared.domain.valueobject.City;
import com.gresk.shared.domain.valueobject.Description;
import com.gresk.shared.domain.valueobject.Name;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

/** Un artista de la cartera de una promotora: su ficha, su caché, su contacto y su perfil de Spotify. */
public final class Artist {

    private final ArtistId        id;
    private final PromoterId      promoterId;
    private Name                  name;
    private City                  origin;
    private Set<MusicGenre>       genres;
    private Description           bio;
    private ArtistFee             fee;
    private FollowerCount         followers;
    private Set<String>           tags;
    private ArtistContact         contact;
    private SocialLinks           socialLinks;
    private SpotifyProfile        spotifyProfile;
    private final Instant         createdAt;

    private AssetId               imageAssetId;    // vacío si no tiene foto
    private ArtistStatus          status;
    private int                   eventsPlayed;
    private double                avgRating;

    private Artist(ArtistId id, PromoterId promoterId, Name name, City origin, Set<MusicGenre> genres, AssetId imageAssetId,
                   Description bio, ArtistStatus status, ArtistFee fee, FollowerCount followers, Set<String> tags,
                   ArtistContact contact, SocialLinks socialLinks, SpotifyProfile spotifyProfile, int eventsPlayed,
                   double avgRating, Instant createdAt) {
        this.id             = Objects.requireNonNull(id);
        this.promoterId     = Objects.requireNonNull(promoterId);
        this.name           = Objects.requireNonNull(name);
        this.origin         = Objects.requireNonNull(origin);
        this.genres         = Set.copyOf(genres);
        this.imageAssetId   = Objects.requireNonNull(imageAssetId);
        this.bio            = Objects.requireNonNull(bio);
        this.status         = Objects.requireNonNull(status);
        this.fee            = Objects.requireNonNull(fee);
        this.followers      = Objects.requireNonNull(followers);
        this.tags           = Set.copyOf(tags);
        this.contact        = Objects.requireNonNull(contact);
        this.socialLinks    = Objects.requireNonNull(socialLinks);
        this.spotifyProfile = Objects.requireNonNull(spotifyProfile);
        this.eventsPlayed   = eventsPlayed;
        this.avgRating      = avgRating;
        this.createdAt      = Objects.requireNonNull(createdAt);
    }

    /** Alta de un artista por su promotora, todavía sin foto, conciertos ni valoraciones. */
    public static Artist create(PromoterId promoterId, Name name, City origin, Set<MusicGenre> genres, Description bio,
                                ArtistStatus status, ArtistFee fee, FollowerCount followers, Set<String> tags,
                                ArtistContact contact, SocialLinks socialLinks, SpotifyProfile spotifyProfile) {
        return new Artist(ArtistId.generate(), promoterId, name, origin, genres, AssetId.of(null), bio, status, fee, followers, tags,
                contact, socialLinks, spotifyProfile, 0, 0.0, Instant.now());
    }

    public static Artist reconstitute(ArtistId id, PromoterId promoterId, Name name, City origin, Set<MusicGenre> genres,
                                      AssetId imageAssetId, Description bio, ArtistStatus status, ArtistFee fee,
                                      FollowerCount followers, Set<String> tags, ArtistContact contact, SocialLinks socialLinks,
                                      SpotifyProfile spotifyProfile, int eventsPlayed, double avgRating, Instant createdAt) {
        return new Artist(id, promoterId, name, origin, genres, imageAssetId, bio, status, fee, followers, tags, contact,
                socialLinks, spotifyProfile, eventsPlayed, avgRating, createdAt);
    }

    /** Sustituye toda la ficha. La foto, los conciertos y la nota se cambian aparte. */
    public void edit(Name name, City origin, Set<MusicGenre> genres, Description bio, ArtistStatus status, ArtistFee fee,
                     FollowerCount followers, Set<String> tags, ArtistContact contact, SocialLinks socialLinks, SpotifyProfile spotifyProfile) {
        this.name           = Objects.requireNonNull(name);
        this.origin         = Objects.requireNonNull(origin);
        this.genres         = Set.copyOf(genres);
        this.bio            = Objects.requireNonNull(bio);
        this.status         = Objects.requireNonNull(status);
        this.fee            = Objects.requireNonNull(fee);
        this.followers      = Objects.requireNonNull(followers);
        this.tags           = Set.copyOf(tags);
        this.contact        = Objects.requireNonNull(contact);
        this.socialLinks    = Objects.requireNonNull(socialLinks);
        this.spotifyProfile = Objects.requireNonNull(spotifyProfile);
    }

    public void changePhoto(AssetId photo) {
        imageAssetId = Objects.requireNonNull(photo);
    }

    public void changeStatus(ArtistStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    /** Un concierto más en su historial. */
    public void countEvent() {
        eventsPlayed++;
    }

    /** @param average media de todas las valoraciones de sus conciertos */
    public void changeRating(double average) {
        avgRating = average;
    }

    public ArtistId        getId()             { return id; }
    public PromoterId      getPromoterId()     { return promoterId; }
    public Name            getName()           { return name; }
    public City            getOrigin()         { return origin; }
    public Set<MusicGenre> getGenres()         { return genres; }
    public AssetId         getImageAssetId()   { return imageAssetId; }
    public Description     getBio()            { return bio; }
    public ArtistStatus    getStatus()         { return status; }
    public ArtistFee       getFee()            { return fee; }
    public FollowerCount   getFollowers()      { return followers; }
    public Set<String>     getTags()           { return tags; }
    public ArtistContact   getContact()        { return contact; }
    public SocialLinks     getSocialLinks()    { return socialLinks; }
    public SpotifyProfile  getSpotifyProfile() { return spotifyProfile; }
    public int             getEventsPlayed()   { return eventsPlayed; }
    public double          getAvgRating()      { return avgRating; }
    public Instant         getCreatedAt()      { return createdAt; }
}
