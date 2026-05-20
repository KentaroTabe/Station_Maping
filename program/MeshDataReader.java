// MeshDataReader.java
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class MeshDataReader {

    /**
     * 指定されたディレクトリ内の全ての.txtまたは.csvファイルから人口データを読み込みます。
     * @param directoryPath 人口データファイルが格納されているフォルダのパス
     * @return PopulationMeshオブジェクトのリスト
     */
    public static List<PopulationMesh> readFromDirectory(String directoryPath) {
        List<PopulationMesh> meshList = new ArrayList<>();
        File dir = new File(directoryPath);

        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("エラー: 人口データディレクトリが見つかりません: " + directoryPath);
            return meshList;
        }

        File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".csv") || name.toLowerCase().endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.err.println("警告: 人口データディレクトリにCSVまたはTXTファイルが見つかりません: " + directoryPath);
            return meshList;
        }

        for (File file : files) {
            // e-StatのファイルはShift_JIS (MS932) のため文字コードを指定
            try (BufferedReader br = new BufferedReader(new FileReader(file, Charset.forName("MS932")))) {
                
                String headerLine = br.readLine();
                if (headerLine == null) continue; // 空のファイルはスキップ

                // 1行目のヘッダーを解析し、列のインデックスを特定
                List<String> headers = Arrays.asList(headerLine.replace("\"", "").split(","));
                
                // ★★★ メッシュコードの列名として "KEY_CODE" もしくは "MESH_ID" を探す ★★★
                int meshCodeIndex = headers.indexOf("KEY_CODE");
                if (meshCodeIndex == -1) {
                    meshCodeIndex = headers.indexOf("MESH_ID");
                }
                
                // ★★★ 人口総数の列名 "T001140001" を探す ★★★
                int populationIndex = headers.indexOf("T001140001");

                if (meshCodeIndex == -1 || populationIndex == -1) {
                    System.err.println("警告: ファイル " + file.getName() + " から必要な列名（KEY_CODE/MESH_ID, T001140001）を特定できませんでした。スキップします。");
                    continue; 
                }

                br.readLine(); // 2行目の日本語ヘッダーは読み飛ばす

                String line;
                while ((line = br.readLine()) != null) {
                    String[] values = line.split(",");
                    if (values.length > Math.max(meshCodeIndex, populationIndex)) {
                        try {
                            String meshCode = values[meshCodeIndex].trim().replace("\"", "");
                            String popStr = values[populationIndex].trim().replace("\"", "");

                            // ★★★ メッシュコードが8桁の行のみを処理するフィルタを追加 ★★★
                            if (meshCode.length() == 8 && !popStr.equals("-") && !popStr.isEmpty()) {
                                int population = Integer.parseInt(popStr);
                                meshList.add(new PopulationMesh(meshCode, population));
                            }
                        } catch (Exception e) {
                            // 不正な形式の行は無視
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        System.out.println(meshList.size() + "件のメッシュデータを読み込みました。");
        return meshList;
    }
}