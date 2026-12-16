package de.ghostnet.controller;

// ein Punkt auf der Weltkarte
public record NetzPunkt(Long id, Double breitengrad, Double laengengrad, Integer groesse, String status) {
}