package com.example.medicationdial.data;

import java.time.LocalTime;

/**
 * Ana sayfadaki "bugünün planı" listesinin bir satırı.
 * pages/home.html: row.time, row.name, row.sub
 */
public record TodayDose(LocalTime time, String name, String sub) {
}
