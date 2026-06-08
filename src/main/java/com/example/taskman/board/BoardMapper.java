package com.example.taskman.board;

import com.example.taskman.board.dto.BoardSummaryResponse;
import com.example.taskman.board.dto.ColumnResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper
public interface BoardMapper {

    @Mapping(source = "workspace.id", target = "workspaceId")
    BoardSummaryResponse toSummary(Board board);

    List<BoardSummaryResponse> toSummaryList(List<Board> boards);

    @Mapping(source = "board.id", target = "boardId")
    ColumnResponse toColumnResponse(BoardColumn column);

    List<ColumnResponse> toColumnResponseList(List<BoardColumn> columns);
}
