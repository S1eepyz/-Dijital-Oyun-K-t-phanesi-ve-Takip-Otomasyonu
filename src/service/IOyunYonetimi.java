package src.service;

import java.util.List;
import src.exception.GecersizVeriException;
import src.model.Oyun;

public interface IOyunYonetimi {
    void oyunEkle(Oyun oyun) throws GecersizVeriException;
    void oyunSil(int id) throws GecersizVeriException;
    List<Oyun> tumOyunlariGetir();
}