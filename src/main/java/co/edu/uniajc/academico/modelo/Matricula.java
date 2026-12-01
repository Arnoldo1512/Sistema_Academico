package co.edu.uniajc.academico.modelo;

/** nota puede ser null (aún sin calificar). Los nombres son solo para mostrar en tablas. */
public record Matricula(int id, int estudianteId, int materiaId, String periodo, Double nota,
                        String estudianteNombre, String materiaNombre, String docenteNombre, Integer semestre) {
 public Matricula(int id,int estudianteId,int materiaId,String periodo,Double nota,String estudianteNombre,String materiaNombre,String docenteNombre) { this(id,estudianteId,materiaId,periodo,nota,estudianteNombre,materiaNombre,docenteNombre,null); }
 public Matricula(int id,int estudianteId,int materiaId,String periodo,Double nota,String estudianteNombre,String materiaNombre) { this(id,estudianteId,materiaId,periodo,nota,estudianteNombre,materiaNombre,null); }
}
