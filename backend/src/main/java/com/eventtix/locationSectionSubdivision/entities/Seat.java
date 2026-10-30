package com.eventtix.locationSectionSubdivision.entities;

import com.eventtix.ticket.entities.Ticket;
import com.eventtix.locationSectionSubdivision.exceptions.CannotDetermineNextSeatNumberWithinSectionException;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.*;
import java.util.stream.Collectors;

@Getter
@Setter
@Entity
@ToString
@Table(name = "seat")
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seated_section_id")
    @ToString.Exclude
    private SeatedSection seatedSection;

    @Column(name = "seat_number")
    private String seatNumber;

    // Column indicator (horizontal movement)
    @Column(name = "coordinate_x")
    private Integer coordinateX;

    // Row indicator (vertical movement)
    @Column(name = "coordinate_y")
    private Integer coordinateY;

    @OneToMany(mappedBy = "seat")
    @ToString.Exclude
    private Set<Ticket> tickets = new LinkedHashSet<>();

    // Need to set seatedSection before calling this method as otherwise I won't be able to determine the next seat number within the section
    public String getNextFreeSeatNumber() throws CannotDetermineNextSeatNumberWithinSectionException {
        if (seatedSection == null) {
            throw new CannotDetermineNextSeatNumberWithinSectionException(this);
        }
        Map<Integer, Integer> maxColsForSpecificRowsBasedOnSectionGrid = new HashMap<>();
        seatedSection.getGridCells()
                .stream()
                .forEach(cell-> {
                    if (cell.x() > maxColsForSpecificRowsBasedOnSectionGrid.getOrDefault(cell.y(), -1)) {
                        maxColsForSpecificRowsBasedOnSectionGrid.put(cell.y(), cell.x());
                    }
                });

        var maxExistingSeatRowNumber = seatedSection.getSeatsWithDefinedSeatNumber()
                .stream()
                .map(s->toCoordinateFromRowNumberStr(s.getRowNumberPartFromSeatNumber()))
                .max(Integer::compareTo)
                .orElse(0);
        var nextSeatColNumberWithinRow = seatedSection.getSeatsWithDefinedSeatNumber()
                .stream()
                .filter(s->toCoordinateFromRowNumberStr(s.getRowNumberPartFromSeatNumber()) == maxExistingSeatRowNumber)
                .map(Seat::getColNumberPartFromSeatNumber)
                .max(Integer::compareTo)
                .orElse(-1) + 1;
        var curRowNumber = maxExistingSeatRowNumber;
        Set<String> existingSeatNumbers = seatedSection.getSeatsWithDefinedSeatNumber()
                .stream()
                .map(Seat::getSeatNumber)
                .collect(Collectors.toSet());

        var curSeatColNumber = nextSeatColNumberWithinRow;
        var existsSeatWithCurrentRowAndColNumber = true;
        do {
            int finalCurSeatColNumber = curSeatColNumber;
            Integer finalCurRowNumber = curRowNumber;
            existsSeatWithCurrentRowAndColNumber = existingSeatNumbers.contains(toAlphabetBase(finalCurRowNumber) + String.valueOf(finalCurSeatColNumber));
            if (existsSeatWithCurrentRowAndColNumber ||
                    (maxColsForSpecificRowsBasedOnSectionGrid.containsKey(curRowNumber) &&
                            curSeatColNumber >= maxColsForSpecificRowsBasedOnSectionGrid.get(curRowNumber))) {
                if (maxColsForSpecificRowsBasedOnSectionGrid.containsKey(curRowNumber)) {
                    // Here in case are grid cells specified for a current max row number based on existing seats
                    // I suppose that the seat numeration is based on grid cell coordinates therefore I check for an empty seat
                    // based on the grid cell coordinates
                    if (curSeatColNumber + 1 <= maxColsForSpecificRowsBasedOnSectionGrid.get(curRowNumber)) {
                        curSeatColNumber += 1;
                    }
                    else {
                        curRowNumber += 1;
                        curSeatColNumber = 0;
                    }
                }
                else {
                    // Otherwise I just increase the column number until there is no seat with such row and column number
                    // without checking if there are grid cells with such coordinates because there are no grid cells for a current row number.
                    // Therefore the numeration which user came up with is more of a custom one
                    curSeatColNumber += 1;
                }
            }
        } while (existsSeatWithCurrentRowAndColNumber);

        return toAlphabetBase(curRowNumber) + String.valueOf(curSeatColNumber);
    }

    private String getRowNumberPartFromSeatNumber() {
        if (seatNumber == null) {
            return null;
        }
        StringBuilder rowNumberPart = new StringBuilder();
        for (int i=0; i<seatNumber.length(); i++) {
            if (Character.isLetter(seatNumber.charAt(i))) {
                rowNumberPart.append(seatNumber.charAt(i));
            } else {
                break;
            }
        }
        return rowNumberPart.toString();
    }

    private int getColNumberPartFromSeatNumber() {
        StringBuilder colNumberPart = new StringBuilder();
        for (int i=seatNumber.length()-1; i>0; i--) {
            if (Character.isDigit(seatNumber.charAt(i))) {
                colNumberPart.append(seatNumber.charAt(i));
            } else {
                break;
            }
        }
        colNumberPart.reverse();
        return Integer.parseInt(colNumberPart.toString());
    }

    private static ArrayList<Character> getAlphabet() {
        ArrayList<Character> alphabet = new ArrayList<>();
        for (char c = 'A'; c <= 'Z'; c++) {
            alphabet.add(c);
        }
        return alphabet;
    }

    // Converts a numeric value to a string just as if the alphabet letters were the symbols of a numeric system which
    // length is equal to the number of letters in the alphabet. It is not purely about numeric system conversion as
    // first letter 'A' is treated as one not as zero like it is in usual numeric systems.
    private static String toAlphabetBase(int val) {
        var alphabet = getAlphabet();
        ArrayList<Integer> numberSystemPositions = new ArrayList<>();
        var curVal = val + 1;
        while (curVal > 0) {
            numberSystemPositions.add((curVal - 1) % alphabet.size());
            curVal = (curVal-1) / alphabet.size();
        }
        var numberSystemPositionsReversed = numberSystemPositions.reversed();
        var characters = numberSystemPositionsReversed
                .stream()
                .map(pos -> alphabet.get(pos).toString())
                .toList();
        StringBuilder stringBuilder = new StringBuilder();
        for (String character : characters) {
            stringBuilder.append(character);
        }
        return stringBuilder.toString();
    }

    // This method converts back to a numeric value from alphabet-based numeric system
    private static int toCoordinateFromRowNumberStr(String rowNumberStr) {
        var alphabet = getAlphabet();
        int val = 0;
        int curPowVal = 1;
        for (int i=rowNumberStr.length()-1; i>=0; i--) {
            val += (alphabet.indexOf(rowNumberStr.charAt(i)) + 1) * curPowVal;
            curPowVal *= alphabet.size();
        }
        return val - 1;
    }

    // Only seat numbers of format letters(row_part)->digits(col_part) are treated as valid
    public static boolean isSeatNumberValid(String seatNumber) {
        int rowNumberPartLength = 0;
        int columnNumberPartLength = 0;
        for (int i=0; i<seatNumber.length(); i++) {
            if (Character.isLetter(seatNumber.charAt(i))) {
                if (columnNumberPartLength > 0) {
                    return false;
                }
                rowNumberPartLength++;
            } else if (Character.isDigit(seatNumber.charAt(i))) {
                if (rowNumberPartLength == 0) {
                    return false;
                }
                columnNumberPartLength++;
            }
            else {
                return false;
            }
        }
        return rowNumberPartLength > 0 && columnNumberPartLength > 0;
    }
}