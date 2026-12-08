package valkyrie.Backend.Service;

import org.hibernate.grammars.hql.HqlParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import valkyrie.Backend.Connectors.ModeloConnector;
import valkyrie.Backend.Enum.BucketType;
import valkyrie.Backend.Enum.ClassificacaoModelo;
import valkyrie.Backend.Exceptions.ArquivoInvalidoException;
import valkyrie.Backend.Models.Entities.ResultadoCrime;
import valkyrie.Backend.Models.ModeloResponse;
import valkyrie.Backend.Repository.ResultadoCrimeRepository;

import java.awt.*;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;

@Service
public class FileService {

    private final ResultadoCrimeRepository repository;
    private final ModeloConnector modeloConnector;
    private final S3Service s3Service;
    private final VideoService videoService;
    private final ImageService imageService;

    public FileService(ResultadoCrimeRepository repository, ModeloConnector modeloConnector, S3Service s3Service,
            VideoService videoService, ImageService imageService) {
        this.repository = repository;
        this.modeloConnector = modeloConnector;
        this.s3Service = s3Service;
        this.videoService = videoService;
        this.imageService = imageService;
    }

    private ResultadoCrime inserir(ModeloResponse resultado, String diferenca, Integer diferencaSeg) {
        ResultadoCrime crime = new ResultadoCrime();

        Set<String> classesCrime = Set.of(
                "burglary",
                "fighting",
                "robbery"
        );

        var predictionsCrime = resultado.getPredictions().stream()
                .filter(prediction ->
                        classesCrime.contains(
                                prediction.getClasse().toLowerCase(Locale.ROOT)
                        )
                )
                .mapToDouble(ModeloResponse.Prediction::getConfidence)
                .toArray();

        double maiorConfianca = Arrays.stream(predictionsCrime)
                .max()
                .orElse(0.0);

        long framesSuspeitos = Arrays.stream(predictionsCrime)
                .filter(confidence -> confidence >= ClassificacaoModelo.BAIXA_EVIDENCIA.getMin())
                .count();

        double percentualSuspeito = predictionsCrime.length > 0
                ? (double) framesSuspeitos / predictionsCrime.length
                : 0.0;

        boolean isCrime = maiorConfianca >= 0.80
                || (maiorConfianca >=  ClassificacaoModelo.BAIXA_EVIDENCIA.getMax() && percentualSuspeito >= ClassificacaoModelo.BAIXA_EVIDENCIA.getMin());

        double accuracy = maiorConfianca * 100;

        crime.setResultado(isCrime);
        crime.setAccuracy(accuracy);
        crime.setDataHora(LocalDateTime.now());
        crime.setTempoProcessamento(diferencaSeg);

        return repository.save(crime);
    }

    public List<ResultadoCrime> buscarTodos() {
        return repository.buscarTodos();
    }

    public List<Object[]> quantidadeCrimesPorMes() {
        return repository.quantidadeCrimesPorMes();
    }

    public ResultadoCrime ChamaModelo(MultipartFile imagem) throws Exception {
        System.out.println("Entrou em ChamaModelo()");
        String nomeArquivoClient = "";

        String contentType = imagem.getContentType();
        nomeArquivoClient = s3Service.uploadSS3(imagem, BucketType.RAW);

        System.out.println("Arquivo subido para RAW: " + nomeArquivoClient);

        nomeArquivoClient = trataImagemVideo(contentType, imagem);

        if (nomeArquivoClient.equalsIgnoreCase(""))
            throw new Exception("Erro ao subir arquivo S3 ou tratar imagem");

        LocalDateTime inicio = LocalDateTime.now();
        ModeloResponse isCrime = modeloConnector.ChamaModelo(nomeArquivoClient);
        LocalDateTime fim = LocalDateTime.now();

        String diferenca = diferencaMinutosSegundos(inicio, fim);
        System.out.println(isCrime);
        Integer diferencaSeg = diferencaEmSegundosFormatada(inicio, fim);

        return this.inserir(isCrime, diferenca, diferencaSeg);
    }

    public static String diferencaMinutosSegundos(LocalDateTime inicio, LocalDateTime fim) {
        Duration duracao = Duration.between(inicio, fim).abs();

        long minutos = duracao.toMinutes();
        int segundos = duracao.toSecondsPart();

        return String.format("%dm%ds", minutos, segundos);
    }

    public static Integer diferencaEmSegundosFormatada(LocalDateTime inicio, LocalDateTime fim) {
        long segundos = Duration.between(inicio, fim).abs().toSeconds();
        return Integer.parseInt(String.valueOf(segundos));
    }

    private String trataImagemVideo(String contentType, MultipartFile imagem) throws Exception {
        String nomeArquivoClient = "";
        try {
            if (contentType != null && contentType.startsWith("video/")) {
                s3Service.uploadSS3(imagem, BucketType.TRUSTED);
                nomeArquivoClient = videoService.processVideo(imagem);
            } else if (contentType != null && contentType.startsWith("image/")) {
                s3Service.uploadSS3(imagem, BucketType.TRUSTED);
                nomeArquivoClient = imageService.processImage(imagem);
            } else {
                throw new ArquivoInvalidoException("Arquivo não é imagem nem video");
            }

            return nomeArquivoClient;
        } catch (IOException io) {
            throw new Exception("Erro ao tentar tratar imagem ou subir no bucket.");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public String buscarMediaTempoProcessamentoUltimos12Meses() {
        Double media = repository.mediaTempoProcessamentoUltimos12Meses();

        if (media == null) {
            return "0m0s";
        }

        long segundos = Math.round(media);

        long minutos = segundos / 60;
        long segundosRestantes = segundos % 60;

        return minutos + "m" + segundosRestantes + "s";
    }
}
