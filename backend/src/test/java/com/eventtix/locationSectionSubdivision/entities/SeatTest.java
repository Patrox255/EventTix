package com.eventtix.locationSectionSubdivision.entities;

import com.eventtix.event.exceptions.CannotDetermineNextSeatNumberWithinSectionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.sql.Array;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class SeatTest {

    @Nested
    class IsSeatNumberValid {
        @Test
        void validSeatNumber() {
            assertThat(Seat.isSeatNumberValid("A1")).isTrue();
            assertThat(Seat.isSeatNumberValid("AA12")).isTrue();
            assertThat(Seat.isSeatNumberValid("Z99")).isTrue();
        }

        @Test
        void invalidWhenStartsWithDigit() {
            assertThat(Seat.isSeatNumberValid("1A")).isFalse();
        }

        @Test
        void invalidWhenOnlyLetters() {
            assertThat(Seat.isSeatNumberValid("ABC")).isFalse();
        }

        @Test
        void invalidWhenOnlyDigits() {
            assertThat(Seat.isSeatNumberValid("123")).isFalse();
        }

        @Test
        void invalidWhenContainsSpecialChars() {
            assertThat(Seat.isSeatNumberValid("A-1")).isFalse();
        }

        @Test
        void invalidWhenDigitsBetweenLetters() {
            assertThat(Seat.isSeatNumberValid("A1B11")).isFalse();
        }
    }

    @Nested
    class GetNextFreeSeatNumber {
        private Seat seat;
        private SeatedSection mockSection;

        @BeforeEach
        void setUp() {
            seat = new Seat();
            mockSection = Mockito.mock(SeatedSection.class);
            seat.setSeatedSection(mockSection);
        }

        @Test
        void throwsWhenSeatedSectionIsNull() {
            seat.setSeatedSection(null);
            assertThatThrownBy(()->seat.getNextFreeSeatNumber())
                    .isInstanceOf(CannotDetermineNextSeatNumberWithinSectionException.class);
        }

        @Test
        void returnsA0WhenNoSeatsExist() throws Exception {
            when(mockSection.getSeatsWithDefinedSeatNumber()).thenReturn(List.of());
            when(mockSection.getGridCells()).thenReturn(List.of());

            String result =  seat.getNextFreeSeatNumber();
            assertThat(result).isEqualTo("A0");
        }

        @Test
        void returnsNextColInSameRowWhenRowNotFull() throws Exception {
            Seat existingSeat = new Seat();
            existingSeat.setSeatNumber("A0");

            when(mockSection.getSeatsWithDefinedSeatNumber()).thenReturn(List.of(existingSeat));
            var sectionOccupiedGridCells = new ArrayList<GridCell>();
            for (int col = 0; col < 5; col++) {
                sectionOccupiedGridCells.add(new GridCell(col, 0));
            }
            when(mockSection.getGridCells()).thenReturn(sectionOccupiedGridCells);

            String result =   seat.getNextFreeSeatNumber();
            assertThat(result).isEqualTo("A1");
        }

        @Test
        void moveToNextRowWhenCurrentRowFull() throws Exception {
            List<Seat> existingSeats = new ArrayList<>();
            for (int col = 0; col < 5; col++) {
                Seat existingSeat = new Seat();
                existingSeat.setSeatNumber("A" + col);
                existingSeats.add(existingSeat);
            }

            when(mockSection.getSeatsWithDefinedSeatNumber()).thenReturn(existingSeats);

            var sectionOccupiedGridCells = new ArrayList<GridCell>();
            for (int row = 0; row < 2; row++) {
                for (int col = 0; col < 5; col++) {
                    sectionOccupiedGridCells.add(new GridCell(col, row));
                }
            }
            when(mockSection.getGridCells()).thenReturn(sectionOccupiedGridCells);

            String result = seat.getNextFreeSeatNumber();
            assertThat(result).isEqualTo("B0");
        }

        @Test
        void movesToNextColWhenGridDefinitionDoesntExist() throws Exception {
            List<Seat> existingSeats = new ArrayList<>();
            for (int col = 0; col < 5; col++) {
                Seat existingSeat = new Seat();
                existingSeat.setSeatNumber("A" + col);
                existingSeats.add(existingSeat);
            }

            when(mockSection.getSeatsWithDefinedSeatNumber()).thenReturn(existingSeats);
            when(mockSection.getGridCells()).thenReturn(List.of());

            String result = seat.getNextFreeSeatNumber();
            assertThat(result).isEqualTo("A5");
        }

        @Test
        void handlesRowRolloverToAA() throws Exception {
            List<Seat> seats = new ArrayList<>();
            for (int row = 0; row < 26; row++) {
                String rowLetter = String.valueOf((char)('A' + row));
                Seat s = new Seat();
                s.setSeatNumber(rowLetter + "0");
                seats.add(s);
            }

            when(mockSection.getSeatsWithDefinedSeatNumber()).thenReturn(seats);
            List<GridCell> gridCells = new ArrayList<>();
            for (int row=0; row<26; row++) {
                gridCells.add(new GridCell(0, row));
            }
            when(mockSection.getGridCells()).thenReturn(gridCells);

            String result = seat.getNextFreeSeatNumber();
            assertThat(result).isEqualTo("AA0");
        }
    }
}