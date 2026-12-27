package com.portafolio.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO que representa un usuario de prueba.
 *
 * <p><b>Campos de runtime:</b> {@code createdAt} y {@code source} se rellenan
 * cuando el usuario se genera dinamicamente.</p>
 *
 * <p><b>Campos de compra:</b> {@code purchaseName}, {@code purchaseCountry},
 * {@code purchaseCity}, {@code purchaseCard}, {@code purchaseMonth},
 * {@code purchaseYear}. Son opcionales y solo se usan en features que
 * requieren checkout (ej. carrito de compras).</p>
 *
 * @author Erick
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class User {

    @JsonProperty("username")
    private String username;

    @JsonProperty("password")
    private String password;

    @JsonProperty("email")
    private String email;

    @JsonProperty("role")
    private String role;

    // ═══════════════════ METADATOS DE RUNTIME ═══════════════════

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("source")
    private String source;

    // ═══════════════════ DATOS DE COMPRA (OPCIONALES) ═══════════════════

    @JsonProperty("purchaseName")
    private String purchaseName;

    @JsonProperty("purchaseCountry")
    private String purchaseCountry;

    @JsonProperty("purchaseCity")
    private String purchaseCity;

    @JsonProperty("purchaseCard")
    private String purchaseCard;

    @JsonProperty("purchaseMonth")
    private String purchaseMonth;

    @JsonProperty("purchaseYear")
    private String purchaseYear;

    // ═══════════════════ CONSTRUCTORES ═══════════════════

    public User() {
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ═══════════════════ GETTERS ═══════════════════

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getCreatedAt() { return createdAt; }
    public String getSource() { return source; }
    public String getPurchaseName() { return purchaseName; }
    public String getPurchaseCountry() { return purchaseCountry; }
    public String getPurchaseCity() { return purchaseCity; }
    public String getPurchaseCard() { return purchaseCard; }
    public String getPurchaseMonth() { return purchaseMonth; }
    public String getPurchaseYear() { return purchaseYear; }

    // ═══════════════════ SETTERS ═══════════════════

    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setSource(String source) { this.source = source; }
    public void setPurchaseName(String purchaseName) { this.purchaseName = purchaseName; }
    public void setPurchaseCountry(String purchaseCountry) { this.purchaseCountry = purchaseCountry; }
    public void setPurchaseCity(String purchaseCity) { this.purchaseCity = purchaseCity; }
    public void setPurchaseCard(String purchaseCard) { this.purchaseCard = purchaseCard; }
    public void setPurchaseMonth(String purchaseMonth) { this.purchaseMonth = purchaseMonth; }
    public void setPurchaseYear(String purchaseYear) { this.purchaseYear = purchaseYear; }

    @Override
    public String toString() {
        return "User{username='" + username + "', role='" + role + "'}";
    }
}