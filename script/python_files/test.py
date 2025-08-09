def notation(r,f):
    return chr(f + ord('a')) + str(8 - r)
def empty(r,f,board):
    return board[r][f] == 9
def inside(r,f):
    return 0 <= r < 8 and 0 <= f < 8
def opponent(r,f,piece,board):
    if board[r][f] == 9:
        return False
    return board[r][f]//10 != piece//10
def sameTeam(r,f,piece,board):
    if board[r][f] == 9:
        return False
    return board[r][f]//10 == piece//10

def valid_moves(r, f, board, en_passant):
    moves = []
    piece = board[r][f]
    if piece == 0: #black pawn
        if inside(r+1,f) and empty(r+1,f,board):
            moves.append(notation(r + 1, f))
        if inside(r+1,f-1) and (opponent(r+1,f-1,piece,board) or (r+1, f-1) == en_passant):
            moves.append(notation(r + 1, f - 1))
        if inside(r+1,f+1) and (opponent(r+1,f+1,piece,board) or (r+1, f+1) == en_passant):
            moves.append(notation(r + 1, f + 1))
        if r ==1 and empty(r+2,f,board):
            moves.append(notation(r + 2, f))
    elif piece == 10: #white pawn
        if inside(r-1,f) and empty(r-1,f,board):
            moves.append(notation(r - 1, f))
        if inside(r-1,f-1) and (opponent(r-1,f-1,piece,board) or (r-1, f-1) == en_passant):
            moves.append(notation(r - 1, f - 1))
        if inside(r-1,f+1) and (opponent(r-1,f+1,piece,board) or (r-1, f+1) == en_passant):
            moves.append(notation(r - 1, f + 1))
        if r == 6 and empty(r-2,f,board):
            moves.append(notation(r - 2, f))
    elif piece%10 == 1: # rook
        for direction in [(1,0),(-1,0),(0,1),(0,-1)]:
            for i in range(1,8):
                new_r = r + i*direction[0]
                new_f = f + i*direction[1]
                if not inside(new_r,new_f):
                    break
                elif empty(new_r,new_f,board):
                    moves.append(notation(new_r, new_f))
                elif opponent(new_r,new_f,piece,board):
                    moves.append(notation(new_r, new_f))
                    break
                else:
                    break
    elif piece%10 == 2: # knight
        for direction in [(1,2),(1,-2),(-1,2),(-1,-2),(2,1),(2,-1),(-2,1),(-2,-1)]:
            new_r = r + direction[0]
            new_f = f + direction[1]
            if inside(new_r,new_f) and not sameTeam(new_r,new_f,piece,board):
                moves.append(notation(new_r, new_f))
    elif piece%10 == 3: # bishop
        for direction in [(1,1),(-1,1),(1,-1),(-1,-1)]:
            for i in range(1,8):
                new_r = r + i*direction[0]
                new_f = f + i*direction[1]
                if not inside(new_r,new_f):
                    break
                elif empty(new_r,new_f,board):
                    moves.append(notation(new_r, new_f))
                elif opponent(new_r,new_f,piece,board):
                    moves.append(notation(new_r, new_f))
                    break
                else:
                    break
    elif piece%10 == 4: # queen
        for direction in [(1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,1),(1,-1),(-1,-1)]:
            for i in range(1,8):
                new_r = r + i*direction[0]
                new_f = f + i*direction[1]
                if not inside(new_r,new_f):
                    break
                elif empty(new_r,new_f,board):
                    moves.append(notation(new_r, new_f))
                elif opponent(new_r,new_f,piece,board):
                    moves.append(notation(new_r, new_f))
                    break
                else:
                    break
    elif piece%10 == 5: # king
        for direction in [(1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,1),(1,-1),(-1,-1)]:
            new_r = r + direction[0]
            new_f = f + direction[1]
            if inside(new_r,new_f) and not sameTeam(new_r,new_f,piece,board):
                moves.append(notation(new_r, new_f))
    return moves



def game_state_generator(moves):
    white = True
    board = [
        [ 1, 2, 3, 4, 5, 3, 2, 1],
        [ 0, 0, 0, 0, 0, 0, 0, 0],
        [ 9, 9, 9, 9, 9, 9, 9, 9],
        [ 9, 9, 9, 9, 9, 9, 9, 9],
        [ 9, 9, 9, 9, 9, 9, 9, 9],
        [ 9, 9, 9, 9, 9, 9, 9, 9],
        [10,10,10,10,10,10,10,10],
        [11,12,13,14,15,13,12,11],
    ]
    en_passant = None
    black_king_position = 'e8'
    white_king_position = 'e1'
    
    def empty_cells(positions): # check if all cells are empty and no valid opponents moves
        return not any(piece_at(position) != 9 for position in positions)
    def not_check(positions, piece, board): # check if all cells are empty and no valid opponents moves
        return not any(contains_any_substring(positions, valid_moves(r,f,board,en_passant)) for r in range(8) for f in range(8) if opponent(r,f, piece, board))
    def piece_at(position: str):
        return board[8 - int(position[1])][ord(position[0]) - ord('a')]
    def contains_any_substring(s, substrings):
        return any(substring in s for substring in substrings)

    castel_white_left_movement = False
    castel_white_right_movement = False
    castel_black_left_movement = False
    castel_black_right_movement = False   

    castel_white_left  = not castel_white_left_movement  and empty_cells(['b1', 'c1', 'd1']) and not_check(['c1', 'd1', 'e1'],11, board)
    castel_white_right = not castel_white_right_movement and empty_cells(['f1', 'g1']) and not_check(['e1', 'f1', 'g1'],11, board)
    castel_black_left  = not castel_black_left_movement  and empty_cells(['b8', 'c8', 'd8']) and not_check(['c8', 'd8', 'e8'],1, board)
    castel_black_right = not castel_black_right_movement and empty_cells(['f8', 'g8']) and not_check(['e8', 'f8', 'g8'],1, board)

    def print_board():
        print()
        for row in board:
            for cell in row:
                print(' '*(2-len(str(cell))),cell,',', end='', sep='')
            print()
        print('en_passant:', en_passant,' '*(4-len(str(en_passant))), 'wL:', 'T' if castel_white_left else 'F', ' wR:', 'T' if castel_white_right else 'F',' bL:', 'T' if castel_black_left else 'F', ' bR:', 'T' if castel_black_right else 'F', ' turn:', 'W' if white else 'B')
    

    def update_castel_conditions(from_position):
        nonlocal castel_white_left_movement, castel_white_right_movement, castel_black_left_movement, castel_black_right_movement, castel_white_left, castel_white_right, castel_black_left, castel_black_right
        if from_position == 'e8':  # Black King
            castel_black_right_movement = True
            castel_black_left_movement = True
        elif from_position == 'e1':  # White King
            castel_white_right_movement = True
            castel_white_left_movement = True
        elif from_position == 'a8':  # Black's left rook
            castel_black_left_movement = True
        elif from_position == 'h8':  # Black's right rook
            castel_black_right_movement = True
        elif from_position == 'a1':  # White's left rook
            castel_white_left_movement = True
        elif from_position == 'h1':  # White's right rook
            castel_white_right_movement = True
        
        castel_white_left  = not castel_white_left_movement  and empty_cells(['b1', 'c1', 'd1']) and not_check(['c1', 'd1', 'e1'], 11, board)
        castel_white_right = not castel_white_right_movement and empty_cells(['f1', 'g1']) and not_check(['e1', 'f1', 'g1'], 11, board)
        castel_black_left  = not castel_black_left_movement  and empty_cells(['b8', 'c8', 'd8']) and not_check(['c8', 'd8', 'e8'], 1, board)
        castel_black_right = not castel_black_right_movement and empty_cells(['f8', 'g8']) and not_check(['e8', 'f8', 'g8'], 1, board)



    def update_board(from_position, to_position, promotion, board):
        # print(from_position, to_position, promotion)
        board[8 - int(to_position[1])][ord(to_position[0]) - ord('a')] = from_piece if promotion == 9 else promotion
        board[8 - int(from_position[1])][ord(from_position[0]) - ord('a')] = 9
        if en_passant == (8 - int(to_position[1]), ord(to_position[0]) - ord('a')) and from_piece%10 == 0:
            board[8 - int(to_position[1]) + (+1 if white else -1)][ord(to_position[0]) - ord('a')] = 9
        
        if from_piece == 15:
           nonlocal white_king_position 
           white_king_position = to_position
        elif from_piece == 5:
            nonlocal black_king_position 
            black_king_position = to_position
    
    dic = {'R': 1, 'N': 2, 'B': 3, 'Q': 4, 'K': 5}
    
    for n, move in enumerate(moves.split()):
        # print()
        # print_board()
        n += 1
        promotion = 9
        rank = -1
        file = -1
        from_position = None
        to_position = None
        
        if move[0] == 'O':
            from_piece = 15 if white else 5
            from_position = 'e1' if white else 'e8'
            promotion  = 9
            if move.count('O') == 2:
                to_position = 'g1' if white else 'g8'
            elif move.count('O') == 3:
                to_position = 'c1' if white else 'c8'
                
            yield n, board, en_passant,castel_white_left, castel_white_right, castel_black_left, castel_black_right, white, move, from_position, to_position, promotion
            
            if move.count('O') == 2:
                board[7 if white else 0][7] = 9
                board[7 if white else 0][5] = 11 if white else 1
            elif move.count('O') == 3:
                board[7 if white else 0][0] = 9
                board[7 if white else 0][3] = 11 if white else 1
            # print_board()
            # print(' '*(2-len(str(n))),n, move,' '*(5-len(move)), from_position,' '*(5-len(from_position)), to_position,' '*(5-len(to_position)))

            update_board(from_position, to_position, promotion, board)
            update_castel_conditions(from_position)

            white = not white
            en_passant = None            
            continue

        i = move.find('=')
        if i != -1:
            promotion = dic[move[i + 1]]
            promotion += 10 if white else 0

        i = 0
        if move[i].isupper():
            from_piece = dic[move[i]]
            i += 1
        else:
            from_piece = 0
            
        from_piece += 10 if white else 0
            
        i += 1 if move[i] == 'x' else 0
        
        if move[i].isdigit() or (move[i].isalpha() and not move[i+1].isdigit()):
            if move[i].isdigit():
                rank = 8 - int(move[i])
            else:
                file = ord(move[i]) - ord('a')
            i += 1
        
        i += 1 if move[i] == 'x' else 0
        
        to_position = move[i:i + 2]

        ranks = [0,1,2,3,4,5,6,7] if rank == -1 else [rank]
        files = [0,1,2,3,4,5,6,7] if file == -1 else [file]
        
        from_position_list = []
        for r in ranks:
            for f in files:
                if board[r][f] == from_piece:
                    from_position_list.append((r,f))
        
        if len(from_position_list) == 1:
            (r,f) = from_position_list[0]
            from_position = chr(f + ord('a')) + str(8-r)
        else:
            temp_board = [row.copy() for row in board]
            for r, f in from_position_list:
                if to_position in valid_moves(r, f, board, en_passant):
                    from_position = chr(f + ord('a')) + str(8-r)
                    update_board(from_position, to_position, 9, temp_board)
                    if not_check([white_king_position if white else black_king_position], from_piece, temp_board):
                        update_board(to_position, from_position, 9, temp_board)
                        break
                    update_board(to_position, from_position, 9, temp_board)
                
        # print_board()
        # print(' '*(2-len(str(n))),n, move,' '*(5-len(move)), from_position,' '*(5-len(from_position)), to_position,' '*(5-len(to_position)))
        yield n, board, en_passant,castel_white_left, castel_white_right, castel_black_left, castel_black_right, white, move, from_position, to_position, promotion

        update_board(from_position, to_position, promotion, board)
        update_castel_conditions(from_position)
        
        if from_piece%10 == 0 and abs(int(from_position[1]) - int(to_position[1])) == 2:
            en_passant = (r + (-1 if white else +1), f)
        else:
            en_passant = None
            
        white = not white
        
def extract_moves(moves):
    if 'clk' in moves:
        return " ".join(moves.split()[1::4])
    else:
        return " ".join(move for i, move in enumerate(moves.split()) if i%3 != 0) # 1,2, 4,5, 7,8, ...





def print_board(n, board, en_passant,castel_white_left, castel_white_right, castel_black_left, castel_black_right, white, move, from_position, to_position, promotion):
    print()
    r = 8
    for row in board:
        print(r, end=' ')
        r -= 1
        for cell in row:
            print(' '*(3-len(str(cell))),cell,',', end='', sep='')
        print()
    print('    a   b   c   d   e   f   g   h')
    print('en_passant:', en_passant,' '*(4-len(str(en_passant))), 'wL:', 'T' if castel_white_left else 'F', ' wR:', 'T' if castel_white_right else 'F',' bL:', 'T' if castel_black_left else 'F', ' bR:', 'T' if castel_black_right else 'F', ' turn:', 'W' if white else 'B')
    print(n,'. ', move,' '*(5-len(move)), from_position,' '*(5-len(from_position)), to_position,' '*(5-len(to_position)), promotion,' '*(2-len(str(promotion))), sep='')

s = '1. e3 e6 2. d3 Bc5 3. Qg4 Qg5 4. Be2 d6 5. Bd2 Bd7 6. Nc3 Nc6 7. Nf3 Rb8 8. Rg1 Nh6 9. O-O-O O-O 10. Na4 '
moves = extract_moves(s)
moves = 'd4 Nf6 c4 e6 Nc3 Bb4 e3 O-O Bd3 d5 cxd5 exd5 Ne2 Re8 O-O b6 f3 c6 Kh1 Ba6 a3 Bxd3 axb4 Bc4 b3 Ba6 Re1 Qd6 Ba3 Bxe2 Rxe2 Nbd7 e4 dxe4 fxe4 Ng4 e5 Qh6 h3 Ne3 Qc1 Nf5 Qxh6 Nxh6 b5 c5 dxc5 Nf5 Kh2 bxc5 Nd5 Nd4 Rf2 Rxe5 Nc3 Nxb3 Rd1 Nb6 Bb2 Rae8 Na4 Re1 Rxe1 Rxe1 Nxb6 axb6 Rf3 Na5 Rg3 g6 Rd3 f5 Rd7 Rb1 Bf6 Rxb5 Rg7+ Kf8 Rxh7 c4 Rc7 Rb2 Bxb2'
# game_state_generator(moves)
# print(moves.split()[51])

for game_state in game_state_generator(moves):
    (n, board, en_passant,castel_white_left, castel_white_right, castel_black_left, castel_black_right, white, move, from_position, to_position, promotion) = game_state
    print_board(n, board, en_passant,castel_white_left, castel_white_right, castel_black_left, castel_black_right, white, move, from_position, to_position, promotion)
        
    # print(n, from_position, to_position, move, promotion)
