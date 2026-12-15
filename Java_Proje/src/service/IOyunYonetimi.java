package service;

import java.util.List;
import exception.GecersizVeriException;
import model.Oyun;

public interface IOyunYonetimi {
    void oyunEkle(Oyun oyun) throws GecersizVeriException;
    void oyunSil(int id) throws GecersizVeriException;
    void oyunPuanGuncelle(int id, double yeniPuan) throws GecersizVeriException;
    void oyunGuncelle(Oyun oyun) throws GecersizVeriException;
    List<Oyun> tumOyunlariGetir();
}