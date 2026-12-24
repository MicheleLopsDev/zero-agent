"""Crea da zero tutti i suoni e le musiche di Zero Agent (docs/26-suoni-e-musica.md).

Uso: python3 strumenti/audio/genera.py      Serve solo numpy. I file finiscono tra le risorse di :ui.
Ogni volta che si lancia dà gli stessi file: anche il rumore è sempre lo stesso.
"""
import re
import wave
from pathlib import Path

import numpy as np

RATE = 22050
OUTPUT = Path(__file__).parents[2] / "ui/src/commonMain/composeResources/files/audio"
SEMITONES = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}


# ---------- Mattoni ----------

def time(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def pitch(name):
    """La frequenza di una nota: "A4" vale 440, "Bb3" e "F#5" hanno l'alterazione in mezzo."""
    letter, accidental, octave = re.fullmatch(r"([A-G])([#b]?)(\d)", name).groups()
    semitone = SEMITONES[letter] + {"": 0, "#": 1, "b": -1}[accidental] + 12 * (int(octave) - 4)
    return 440 * 2 ** ((semitone - 9) / 12)


def sweep(start, end, seconds, shape="sine"):
    """Un suono che scivola da una frequenza all'altra."""
    turns = np.cumsum(np.geomspace(start, end, len(time(seconds)))) / RATE
    wave_ = np.sin(2 * np.pi * turns)
    if shape == "sine":
        return wave_
    # Poche armoniche dispari: un'onda quadra morbida, senza fischi.
    return wave_ + np.sin(6 * np.pi * turns) / 3 + np.sin(10 * np.pi * turns) / 5


def noise(seconds, low, high, seed=1):
    """Rumore limitato tra due frequenze."""
    count = len(time(seconds))
    spectrum = np.fft.rfft(np.random.default_rng(seed).standard_normal(count))
    frequencies = np.fft.rfftfreq(count, 1 / RATE)
    spectrum[(frequencies < low) | (frequencies > high)] = 0
    sound = np.fft.irfft(spectrum, count)
    return sound / np.abs(sound).max()


def fade(sound, attack=0.003, decay=None):
    """Attacco rapido e coda che si spegne; senza [decay] il volume resta costante fino alla fine."""
    t = np.arange(len(sound)) / RATE
    envelope = np.minimum(1, t / attack) * np.minimum(1, (t[-1] - t) / 0.01)
    return sound * envelope * (1 if decay is None else np.exp(-t / decay))


def pluck(frequency, seconds, decay, harmonics, brightness):
    """Una corda o una lamina: le armoniche più alte sono più deboli e si spengono prima."""
    t = time(seconds)
    parts = [np.sin(2 * np.pi * frequency * n * t) * np.exp(-t * n**0.7 / decay) / n**brightness
             for n in harmonics if frequency * n < RATE / 2.2]
    return fade(sum(parts))


def sequence(*parts):
    """Suoni messi in fila: ogni parte è (inizio in secondi, suono)."""
    result = np.zeros(max(int(start * RATE) + len(sound) for start, sound in parts))
    for start, sound in parts:
        first = int(start * RATE)
        result[first:first + len(sound)] += sound
    return result


# ---------- Strumenti ----------

def bass(note, seconds):
    return pluck(pitch(note), seconds + 0.15, 0.45, range(1, 13), 0.7)


def guitar(note, seconds):
    """Chitarra elettrica con il tremolo."""
    sound = pluck(pitch(note), seconds + 0.5, 1.1, range(1, 12), 1.1)
    return sound * (1 + 0.35 * np.sin(2 * np.pi * 6 * np.arange(len(sound)) / RATE))


def nylon(note, seconds):
    return pluck(pitch(note), seconds + 0.2, 0.4, range(1, 7), 1.5)


def vibraphone(note, seconds):
    sound = pluck(pitch(note), seconds + 0.8, 0.9, (1, 4), 1.2)
    return sound * (1 + 0.2 * np.sin(2 * np.pi * 4.5 * np.arange(len(sound)) / RATE))


def balalaika(note, seconds):
    """Le note lunghe si tengono vive con il tremolo: la stessa corda pizzicata molte volte."""
    if seconds < 0.4:
        return pluck(pitch(note), seconds + 0.2, 0.25, range(1, 12), 0.8)
    strokes = round(seconds * 13)
    return sequence(*((n * seconds / strokes, (0.55 + 0.45 * n / strokes) * pluck(pitch(note), 0.2, 0.12, range(1, 12), 0.8)) for n in range(strokes)))


def beep(note, seconds, decay=0.12):
    return fade(sweep(pitch(note), pitch(note), seconds, "square"), decay=decay)


def kick():
    return fade(sweep(190, 55, 0.16), decay=0.05)


def hat(seed=1):
    return fade(noise(0.05, 5000, 10500, seed), attack=0.001, decay=0.012)


def brush(seed=2):
    return fade(noise(0.18, 1200, 7000, seed), attack=0.01, decay=0.05)


def wood(frequency):
    return fade(sweep(frequency, frequency * 0.96, 0.08), attack=0.001, decay=0.018)


# ---------- Effetti: volume massimo e suono ----------

def effects():
    knock = fade(noise(0.09, 150, 1400), attack=0.001, decay=0.015)
    motor = sum(sweep(f, f * 1.25, 0.7, "square") / n for n, f in enumerate((185, 277, 370), start=1))
    return {
        # Movimento: piano, perché si ripete di continuo
        "step": (0.10, fade(noise(0.05, 300, 2200, 3), attack=0.001, decay=0.011)),
        "jump": (0.22, fade(sweep(240, 520, 0.16, "square"), decay=0.07)),
        "somersault": (0.28, sequence((0, fade(sweep(330, 700, 0.14, "square"), decay=0.06)), (0.07, fade(sweep(500, 1050, 0.18, "square"), decay=0.07)))),
        "dash": (0.32, fade(noise(0.35, 900, 5000, 4), attack=0.05, decay=0.12) + 0.4 * fade(sweep(700, 260, 0.35), decay=0.12)),
        "land": (0.20, knock + 0.8 * fade(sweep(420, 170, 0.09), decay=0.025)),
        "grab": (0.24, sequence((0, wood(620)), (0.045, wood(470)))),
        "lift": (0.20, fade(motor, attack=0.08, decay=0.35)),
        "door": (0.32, sequence((0, fade(noise(0.28, 400, 3000, 5), attack=0.12, decay=0.3)), (0.27, knock + fade(sweep(210, 120, 0.09), decay=0.03)))),
        "elevator": (0.26, sequence((0, fade(motor, attack=0.05, decay=0.5)), (0, 0.7 * pluck(pitch("E6"), 0.6, 0.25, (1, 3), 1.5)))),
        # Ricerca
        "search": (0.16, sequence((0, wood(1500)), (0.05, 0.6 * wood(1150)))),
        "found": (0.38, sequence((0, beep("A5", 0.12)), (0.08, beep("C#6", 0.12)), (0.16, beep("E6", 0.3, 0.1)))),
        "nothing": (0.26, sequence((0, wood(330)), (0.11, wood(260)))),
        "alarm": (0.32, sequence(*((0.22 * n, fade(sweep(880 if n % 2 == 0 else 660, 880 if n % 2 == 0 else 660, 0.2, "square"))) for n in range(4)))),
        # Terminali
        "unlocked": (0.40, sequence((0, beep("E5", 0.1)), (0.08, beep("B5", 0.1)), (0.16, beep("E6", 0.35, 0.14)))),
        "room_done": (0.45, sequence(*((0.1 * n, beep(note, 0.45, 0.18)) for n, note in enumerate(("E5", "G#5", "B5", "E6", "G#6"))))),
        "locked": (0.42, sequence((0, beep("E5", 0.14)), (0.12, beep("Bb4", 0.14)), (0.24, beep("E4", 0.4, 0.16)))),
        # Pericoli: i più acuti e riconoscibili
        "robot_alert": (0.34, sequence((0, fade(sweep(1250, 1700, 0.09, "square"))), (0.12, fade(sweep(1250, 1900, 0.14, "square"))))),
        "beam_charge": (0.34, fade(sweep(300, 1500, 0.95, "square"), attack=0.8) * (1 + 0.5 * np.sin(2 * np.pi * 22 * time(0.95)))),
        "beam": (0.48, fade(sweep(2600, 300, 0.28, "square") + 0.7 * noise(0.28, 1500, 9000, 6), decay=0.09)),
        "rival": (0.42, sequence(*((0.13 * n, 0.8 * beep("F5", 0.1, 0.2)) for n in range(3)), (0.42, beep("F#5", 0.5, 0.25)), (0.42, beep("C5", 0.5, 0.25)))),
        "crackle": (0.2, fade(noise(0.5, 1800, 7000, 9) * (np.sin(2 * np.pi * 50 * time(0.5)) > 0.55) + 0.4 * sweep(100, 100, 0.5, "square"), attack=0.08, decay=0.3)),
        "spark": (0.45, fade(noise(0.25, 2500, 9500, 11) + 0.5 * sweep(1400, 200, 0.25, "square"), decay=0.07)),
        "shock": (0.5, fade(noise(0.45, 900, 9000, 10) * (np.sin(2 * np.pi * 70 * time(0.45)) > 0) + 0.8 * sweep(180, 60, 0.45, "square"), decay=0.16)),
        "caught": (0.55, fade(sweep(520, 90, 0.7, "square"), decay=0.35) + 0.5 * fade(noise(0.7, 200, 2500, 7), decay=0.12)),
        "fall": (0.42, fade(sweep(900, 130, 0.8), attack=0.03, decay=0.6)),
        "lever": (0.40, sequence((0, wood(520)), (0.06, wood(390)), (0.1, 0.8 * fade(sweep(620, 900, 0.12, "square"), decay=0.05)))),
        "trapdoor": (0.46, sequence((0, fade(sweep(340, 150, 0.22, "square"), decay=0.1)), (0.05, knock), (0.16, 0.8 * knock))),
        # Poteri
        "emp": (0.55, fade(sweep(2000, 80, 0.45, "square"), decay=0.13) + 0.6 * fade(noise(0.45, 2000, 10000, 8), decay=0.05)),
        "vanish": (0.32, fade((sweep(500, 1400, 0.6) + sweep(506, 1430, 0.6)) / 2, attack=0.1, decay=0.3)),
        "bonus": (0.40, sequence(*((0.05 * n, beep(note, 0.25, 0.09)) for n, note in enumerate(("D5", "A5", "D6", "F#6"))))),
        "denied": (0.30, sequence((0, beep("G4", 0.1, 0.2)), (0.12, beep("F#4", 0.18, 0.15)))),
        # Tempo
        "time_warning": (0.50, sequence(*((0.3 * n, pluck(pitch("B5"), 0.8, 0.3, (1, 2.76, 5.4), 0.8)) for n in range(3)))),
        "heartbeat": (0.45, sequence((0, fade(sweep(560, 230, 0.12, "square"), decay=0.05)), (0.17, 0.7 * fade(sweep(480, 200, 0.12, "square"), decay=0.05)))),
        # Cifrario
        "ring_turn": (0.26, sequence((0, wood(900)), (0.02, 0.6 * knock))),
        "ring_solved": (0.40, sequence((0, wood(700)), (0.03, pluck(pitch("A5"), 0.6, 0.25, (1, 2, 3), 1)), (0.12, pluck(pitch("E6"), 0.7, 0.3, (1, 2, 3), 1)))),
        "cipher_solved": (0.48, sequence(*((0.11 * n, pluck(pitch(note), 1.1, 0.45, (1, 2, 3), 1)) for n, note in enumerate(("A4", "C#5", "E5", "A5", "C#6", "E6"))))),
        # Fine del livello
        "won": (0.55, sequence(*((start, beep(note, length, 0.35)) for start, note, length in (
            (0, "D5", 0.2), (0.15, "D5", 0.2), (0.3, "F#5", 0.3), (0.55, "A5", 0.3), (0.8, "D5", 1.4), (0.8, "F#5", 1.4), (0.8, "A5", 1.4), (0.8, "D6", 1.4))))),
        "lost": (0.50, sequence(*((start, guitar(note, length)) for start, note, length in (
            (0, "A4", 0.4), (0.4, "G4", 0.4), (0.8, "F4", 0.4), (1.2, "D4", 1.6), (1.2, "G#3", 1.6))))),
    }


# ---------- Musiche ----------

class Track:
    """Un brano che si ripete: ciò che supera la fine, eco compresa, ricomincia dall'inizio e così non c'è stacco."""

    def __init__(self, tempo, bars, beats=4):
        self.beat = 60 / tempo
        self.bars = bars
        self.beats = beats
        self.sound = np.zeros(int(bars * beats * self.beat * RATE))

    def add(self, beat, sound, volume):
        first = int(beat * self.beat * RATE)
        np.add.at(self.sound, (first + np.arange(len(sound))) % len(self.sound), sound * volume)

    def melody(self, instrument, bars, volume, first_bar=0):
        """Le battute sono testi come "A4:1.5 -:0.5 C5:2": nota e durata in quarti, il trattino è una pausa."""
        for index, bar in enumerate(bars):
            beat = (first_bar + index) * self.beats
            for note, length in (item.split(":") for item in bar.split()):
                if note != "-":
                    self.add(beat, instrument(note, float(length) * self.beat), volume)
                beat += float(length)
            assert beat == (first_bar + index + 1) * self.beats, f"Battuta sbagliata: {bar}"

    def chords(self, instrument, bars, rhythm, volume):
        """Un accordo a battuta, come "D3 F3 A3", ripetuto nei quarti indicati da [rhythm]."""
        for index, chord in enumerate(bars):
            for beat in rhythm:
                for note in chord.split():
                    self.add(index * self.beats + beat, instrument(note, 0.5 * self.beat), volume)

    def rhythm(self, sound, beats, volume):
        for bar in range(self.bars):
            for beat in beats:
                self.add(bar * self.beats + beat, sound, volume)

    def echo(self, seconds, amount):
        """Il riverbero di una stanza grande, anche lui in cerchio."""
        room = noise(seconds, 200, 5000, 9) * np.exp(-time(seconds) * 5 / seconds)
        room /= np.sqrt((room**2).sum())
        wet = np.fft.irfft(np.fft.rfft(self.sound) * np.fft.rfft(room, len(self.sound)), len(self.sound))
        self.sound = self.sound + amount * wet


def title():
    track = Track(tempo=116, bars=16)
    track.melody(bass, [
        "D2:1 F2:1 A2:1 C3:1", "D3:1 C3:1 A2:1 F2:1", "G2:1 Bb2:1 D3:1 Bb2:1", "D2:1 E2:1 F2:1 A2:1",
        "Bb2:1 D3:1 F3:1 D3:1", "G2:1 Bb2:1 D3:1 G2:1", "A2:1 C#3:1 E3:1 G3:1", "A2:1 G2:1 E2:1 C#2:1",
        "D2:1 F2:1 A2:1 D3:1", "F2:1 A2:1 C3:1 A2:1", "G2:1 Bb2:1 D3:1 Bb2:1", "Bb2:1 A2:1 G2:1 F2:1",
        "E2:1 G2:1 Bb2:1 D3:1", "A2:1 C#3:1 E3:1 C#3:1", "D3:1 A2:1 F2:1 D2:1", "A2:1 G2:1 E2:1 C#2:1",
    ], 0.55)
    track.melody(guitar, [
        "-:0.5 D4:0.5 E4:0.5 F4:0.5 A4:2", "G#4:0.5 A4:1.5 F4:2", "-:0.5 G4:0.5 A4:0.5 Bb4:0.5 D5:2", "C#5:0.5 D5:0.5 A4:3",
        "-:0.5 Bb4:0.5 A4:0.5 G4:0.5 F4:2", "E4:0.5 F4:0.5 G4:1 Bb4:2", "A4:1 G4:0.5 E4:0.5 C#4:2", "E4:1 C#4:1 A3:2",
        "D5:1.5 C5:0.5 A4:2", "C5:1.5 A4:0.5 F4:2", "Bb4:1 A4:0.5 G4:0.5 D4:2", "F4:1 G4:0.5 A4:0.5 Bb4:2",
        "G4:1 Bb4:1 E5:2", "C#5:1 E5:0.5 C#5:0.5 A4:2", "D5:3 -:1", "-:2 A4:0.5 G4:0.5 E4:0.5 C#4:0.5",
    ], 0.42)
    track.chords(nylon, [
        "F3 A3 D4", "F3 A3 C4", "G3 Bb3 D4", "F3 A3 D4", "F3 Bb3 D4", "G3 Bb3 D4", "G3 C#4 E4", "G3 C#4 E4",
        "F3 A3 D4", "F3 A3 C4", "G3 Bb3 D4", "F3 Bb3 D4", "G3 Bb3 E4", "G3 C#4 E4", "F3 A3 D4", "G3 C#4 E4",
    ], (1.5, 3.5), 0.13)
    track.rhythm(brush(), (1, 3), 0.16)
    track.rhythm(hat(), (0, 1, 1.67, 2, 3, 3.67), 0.10)
    track.rhythm(kick(), (0, 2), 0.35)
    track.echo(1.6, 0.30)
    return track


def elevator():
    track = Track(tempo=132, bars=16)
    roots = "F2 C3|F2 C3|G2 D3|C2 G2|A2 E3|D2 A2|G2 D3|C2 G2|F2 C3|F2 C3|Bb2 F3|Bb2 F3|A2 D2|G2 C2|F2 C3|C2 G2"
    track.melody(bass, [f"{low}:1.5 {high}:0.5 {high}:1.5 {low}:0.5" for low, high in map(str.split, roots.split("|"))], 0.45)
    track.chords(nylon, [
        "E3 A3 C4", "E3 A3 C4", "F3 Bb3 D4", "E3 Bb3 D4", "G3 C4 E4", "F#3 C4 E4", "F3 Bb3 D4", "E3 Bb3 D4",
        "E3 A3 C4", "Eb3 A3 C4", "F3 A3 D4", "F3 G3 Db4", "G3 C4 E4", "F3 Bb3 D4", "E3 A3 C4", "E3 Bb3 D4",
    ], (0, 1.5, 3), 0.17)
    track.melody(vibraphone, [
        "A4:1.5 C5:0.5 E5:2", "D5:0.5 C5:1 A4:0.5 -:2", "Bb4:1.5 D5:0.5 F5:2", "E5:0.5 D5:1 Bb4:0.5 G4:2",
        "C5:1.5 E5:0.5 G5:2", "F#5:0.5 E5:1 C5:0.5 A4:2", "Bb4:1 A4:0.5 Bb4:0.5 D5:2", "C5:0.5 Bb4:0.5 G4:1 E4:2",
        "A4:1.5 C5:0.5 E5:2", "Eb5:1.5 C5:0.5 A4:2", "D5:1.5 F5:0.5 A5:2", "G5:1 F5:0.5 Db5:0.5 Bb4:2",
        "C5:1 E5:1 D5:1 C5:1", "Bb4:1 D5:1 C5:1 Bb4:1", "A4:2.5 -:1.5", "-:4",
    ], 0.34)
    track.rhythm(hat(), np.arange(0, 4, 0.5), 0.07)
    for bar in range(0, track.bars, 2):
        # La clave, due battute alla volta: è il ritmo di Cuba.
        for beat in (0, 1.5, 3, 5, 6):
            track.add(bar * 4 + beat, wood(1250), 0.13)
    track.echo(0.9, 0.20)
    return track


def rooms():
    track = Track(tempo=84, bars=16)
    seconds = len(track.sound) / RATE
    t = np.arange(len(track.sound)) / RATE
    # Il ronzio dei macchinari: le frequenze fanno giri interi, così il brano si chiude senza scatti.
    for frequency, volume in ((73.4, 0.07), (110, 0.05), (146.8, 0.05), (220.2, 0.03), (440.5, 0.012)):
        turns = round(frequency * seconds)
        track.sound += volume * np.sin(2 * np.pi * turns * t / seconds) * (1 + 0.5 * np.sin(2 * np.pi * 3 * t / seconds))
    track.melody(bass, [
        "D2:1.5 D2:1 F2:0.5 E2:1", "D2:1.5 -:2.5", "D2:1.5 D2:1 F2:0.5 G#2:1", "A2:1.5 -:2.5",
        "D2:1.5 D2:1 F2:0.5 E2:1", "D2:1.5 -:2.5", "Bb2:1.5 Bb2:1 A2:0.5 G2:1", "A2:1.5 -:2.5",
    ] * 2, 0.50)
    track.melody(vibraphone, [
        "-:4", "-:2 A4:0.5 G#4:1.5", "-:4", "-:4", "-:4", "-:2 F5:0.5 E5:1.5", "-:4", "-:1 C#5:1 E4:2",
        "-:4", "-:2 D5:0.5 C#5:1.5", "-:4", "-:4", "-:4", "-:1.5 A5:0.5 G#5:0.5 E5:1.5", "-:4", "-:4",
    ], 0.28)
    track.rhythm(hat(), (1, 3), 0.09)
    for bar in range(3, track.bars, 4):
        # Una telescrivente lontana.
        for beat in (0, 0.25, 0.5, 1, 1.25, 1.75, 2, 2.25):
            track.add(bar * 4 + beat, wood(1900), 0.03)
    track.echo(2.4, 0.45)
    return track


def hurry():
    track = Track(tempo=140, bars=16)
    pattern = "D2:0.5 D2:0.5 D3:0.5 D2:0.5 F2:0.5 D2:0.5 E2:0.5 C#2:0.5"
    higher = "F2:0.5 F2:0.5 F3:0.5 F2:0.5 G#2:0.5 F2:0.5 G2:0.5 E2:0.5"
    turn = "A2:0.5 A2:0.5 A3:0.5 A2:0.5 C#3:0.5 A2:0.5 Bb2:0.5 G2:0.5"
    track.melody(bass, ([pattern] * 4 + [higher] * 2 + [turn] * 2) * 2, 0.50)
    track.melody(guitar, [
        "-:4", "-:2 A4:0.5 G#4:1.5", "-:4", "-:2 F5:0.5 E5:1.5", "G#4:2 C5:2", "B4:1 C5:3", "C#5:2 E5:2", "Bb4:1 A4:3",
        "D5:0.5 A4:0.5 -:3", "-:2 A4:0.5 G#4:1.5", "D5:0.5 A4:0.5 -:3", "-:2 F5:0.5 E5:1.5", "G#4:2 C5:2", "D5:1 C5:3", "C#5:1 E5:1 G5:2", "F5:1 E5:3",
    ], 0.30)
    track.rhythm(kick(), (0, 1, 2, 3), 0.45)
    track.rhythm(brush(), (1, 3), 0.22)
    track.rhythm(hat(), np.arange(0, 4, 0.5), 0.10)
    track.echo(1.2, 0.25)
    return track


def credits():
    """"Oci ciornie": la melodia è di Florian Hermann (1822-1892), "Valse Hommage" op. 21, 1879. L'arrangiamento è nostro."""
    track = Track(tempo=126, bars=32, beats=3)
    verse = [
        "Bb4:1.5 A4:0.5 A4:1", "-:1 G#4:1 A4:1", "Bb4:1.5 A4:0.5 A4:1", "-:1 A4:1 D5:1",
        "D5:1.5 C#5:0.5 D5:1", "-:1 E5:1 F5:1", "E5:1.5 D5:0.5 D5:1", "-:1 F5:1 G5:1",
        "F5:1.5 E5:0.5 E5:1", "-:1 E5:1 F5:1", "E5:1.5 D5:0.5 D5:1", "-:1 G#4:1 A4:1",
        "Bb4:1.5 A4:0.5 A4:1", "-:1 E4:1 A4:1", "G4:1.5 F#4:0.5 F4:1",
    ]
    pickup = ["-:1 G#4:1 A4:1"]
    # Prima la chitarra da sola, poi la balalaica con la chitarra che risponde sotto.
    track.melody(guitar, pickup + verse, 0.42)
    track.melody(balalaika, pickup + verse, 0.42, first_bar=16)
    track.melody(guitar, [
        "C#4:3", "E4:3", "D4:3", "A3:3", "G3:3", "C#4:3", "D4:3", "F4:3", "D4:3", "Bb3:3", "A3:3", "D4:3", "C#4:3", "E4:3", "D4:3",
    ], 0.20, first_bar=17)
    minor, dominant, fourth = "F3 A3 D4", "G3 C#4 E4", "G3 Bb3 D4"
    harmony = [minor] + [dominant] * 2 + [minor] * 2 + [dominant] * 2 + [minor] * 2 + [fourth] * 2 + [minor] * 2 + [dominant] * 2 + [minor]
    track.chords(nylon, harmony * 2, (1, 2), 0.17)
    roots = {minor: ("D2:3", "A2:3"), dominant: ("A2:3", "E2:3"), fourth: ("G2:3", "D3:3")}
    track.melody(bass, [roots[chord][index % 2] for index, chord in enumerate(harmony * 2)], 0.50)
    for bar in range(16, 32):
        track.add(bar * 3 + 1, brush(), 0.12)
        track.add(bar * 3 + 2, brush(), 0.12)
    track.echo(1.4, 0.28)
    return track


# ---------- File ----------

def save(name, sound, peak):
    sound = sound / np.abs(sound).max() * peak
    with wave.open(str(OUTPUT / f"{name}.wav"), "wb") as file:
        file.setparams((1, 2, RATE, 0, "NONE", None))
        file.writeframes((sound * 32767).astype("<i2").tobytes())


def main():
    OUTPUT.mkdir(parents=True, exist_ok=True)
    for name, (peak, sound) in effects().items():
        save(name, sound, peak)
    # La musica resta sotto agli effetti: contano di più.
    for track, peak in ((title, 0.60), (elevator, 0.50), (rooms, 0.45), (hurry, 0.55), (credits, 0.55)):
        save(f"music_{track.__name__}", track().sound, peak)


if __name__ == "__main__":
    main()
