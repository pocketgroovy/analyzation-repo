(function () {
    'use strict';
    var app = angular.module('BijinApp');

    app.directive('gcsFileDropzone', function () {
        return {
            restrict: 'A',
            scope: {
                newFiles: '=ngModel',
                required: '=',
                images: '=',
                noImgFlg: '=noImageFlg'
            },
            require: 'ngModel',
            link: function (scope, element, attrs, ngModelController) {
                var checkSize, checkLength, isTypeValid, processDragOverOrEnter, validMimeTypes, readerOnLoad, drawImagePreview, cancel, newImageDictionary, existingImageDictionary, imageId, init, processSelectFile;

                newImageDictionary = {};
                existingImageDictionary = {};
                imageId = 0;

                function validate(value) {
                    //requiredが指定されている場合　バリデーションを設定
                    if (attrs.required) {
                        var valid = (scope.newFiles && scope.newFiles.length > 0) ? true : false;
                        ngModelController.$setValidity('fileDropzone', valid);
                    }
                    return value;
                }

                cancel = function (event) {
                    var target = event.srcElement || event.target;
                    var currentTarget = event.currentTarget || event.this;
                    if (target.className == "entypo-cancel icon-xl") {
                        // New image
                        var image = newImageDictionary[currentTarget.id];
                        if (image) {
                            return scope.$apply(function () {
                                for (var i = 0; i < scope.newFiles.length; i++) {
                                    if (scope.newFiles[i] == image) {
                                        scope.newFiles.splice(i, 1);

                                        var currentTargetParent = currentTarget.parentNode;
                                        // if(event.currentTarget){
                                        //     currentTarget.remove();
                                        // }else{
                                            currentTargetParent.removeChild(currentTarget);
                                            scope.noImgFlg = true;
                                        // }
                                        return;
                                    }
                                }
                            });
                        } else {
                            return scope.$apply(function () {
                                // existing file
                                var image = existingImageDictionary[currentTarget.id];
                                if(Array.isArray(scope.newFiles)){
                                    scope.newFiles[currentTarget.id] = '';
                                }else{
                                    scope.newFiles = '';
                                }
                                var currentTargetParent = currentTarget.parentNode;
                                currentTargetParent.removeChild(currentTarget);
                                //drawNoImagePreview('/images/client/user.png');
                                scope.noImgFlg = true;
                            });
                        }
                    }
                };

                drawImagePreview = function (image, newImage, existingImage) {
                    // 画像サムネイルと削除ボタンの表示
                    var iconClass = "entypo-cancel";
                    var imageThumb = angular.element("<div id='" + imageId + "' class='dropzoneImageThumbReport' style='background: #fff url(" + image + ") no-repeat center center; background-size: contain;'></div>");
                    angular.element(imageThumb).append("<div class='dropzoneImageThumbDeleteButton' style='top: -10px; right: -10px;'>" +
                        "<div class='" + iconClass + " icon-xl' style='cursor: pointer;top: -9px;left: -9px;bottom: 0;right: 0;color: black;position: relative;'></div>" +
                        "</div>").bind('click', cancel);

                    element.append(imageThumb);

                    newImageDictionary[imageId] = newImage;
                    existingImageDictionary[imageId] = existingImage;
                    imageId = imageId + 1;
                };

                processSelectFile = function(event) {
                    // ドロップエリアをクリックした場合の処理
                    event.stopPropagation();
                    event.preventDefault();
                    var selectedFiles = event.target.files;
                    for (var i = 0; i < selectedFiles.length; i++) {
                        var reader = new FileReader();
                        reader.onload = readerOnLoad;
                        reader.file = selectedFiles[i];
                        reader.readAsDataURL(selectedFiles[i]);
                        scope.noImgFlg = false;
                    }
                    event.target.value = null;
                    return false;
                }

                init = function () {
                    if (scope.newFiles) {
                        if(Array.isArray(scope.newFiles)){
                            for (var i = 0; i < scope.newFiles.length; i++) {
                                var image = scope.newFiles[i];
                                drawImagePreview('/' + image, null, image);
                            }
                            scope.noImgFlg = false;
                        }else{
                            var image = scope.newFiles;
                            var subdir = attrs.initSubdir;
                             drawImagePreview('/' + subdir + image, null, image);
                             scope.noImgFlg = false;
                        }
                    }else{
                        scope.noImgFlg = true;
                    }
                    //ファイル選択画面を開くためにinput要素を追加　画面上には表示されない
                    var fileInput = angular.element('<input type="file" class="img-input" id="' + attrs.name + '" ng-model="' + attrs.ngModel + '" />');
                    element.append(fileInput).bind('change', processSelectFile);
                };

                ngModelController.$parsers.unshift(validate);
                ngModelController.$formatters.unshift(validate);

                init();

                processDragOverOrEnter = function (event) {
                    //ファイルをドロップした場合の処理
                    if (event != null) {
                        event.preventDefault();
                    }
                    event.dataTransfer.dropEffect = 'copy';
                    return true;
                };

                validMimeTypes = attrs.gcsFileDropzone;
                checkSize = function (size) {
                    var _ref;
                    if (size > 5*1024*1024) {
                        alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
                        return false;
                    }
                    if (((_ref = attrs.maxFileSize) === (void 0) || _ref === '') || (size / 1024) / 1024 < attrs.maxFileSize) {
                        return true;
                    } else {
                        alert("アップロードできるファイルサイズは最大" + attrs.maxFileSize + " MB以下です");
                        return false;
                    }
                };
                checkLength = function (length) {
                    if (length < attrs.maxFileLength || length === '' || !attrs.maxFileLength) {
                        return true;
                    } else {
                        alert("ファイル登録可能数は" + attrs.maxFileLength + " 枚です");
                        return false;
                    }
                };

                isTypeValid = function (type) {
                    if ((validMimeTypes === (void 0) || validMimeTypes === '') || validMimeTypes.indexOf(type) > -1) {
                        return true;
                    } else {
                        alert("無効なファイルの種類  ファイルには、次のいずれかのタイプでなければなりません " + validMimeTypes);
                        return false;
                    }
                };



                readerOnLoad = function (event) {
                    //ファイル読み込み後、拡張子、サイズ、枚数のチェック。その後ファイル追加
                    var file, type, size, length;
                    file = event.target.file;
                    type = file.type;
                    size = file.size;
                    length = scope.newFiles ? scope.newFiles.length : '';
                    if (checkSize(size) && checkLength(length) && isTypeValid(type)) {
                        return scope.$apply(function () {
                            if (!scope.newFiles) {
                                scope.newFiles = new Array();
                            }
                            scope.newFiles.push(file);
                            drawImagePreview(event.target.result, file);
                        });
                    }
                };



                element.bind('dragover', processDragOverOrEnter);
                element.bind('dragenter', processDragOverOrEnter);
                return element.bind('drop', function (event) {
                    if (event != null) {
                        event.stopPropagation();
                        event.preventDefault();
                    }

                    var selectedFiles = event.dataTransfer.files;
                    for (var i = 0; i < selectedFiles.length; i++) {
                        var reader = new FileReader();
                        reader.onload = readerOnLoad;
                        reader.file = selectedFiles[i];
                        reader.readAsDataURL(selectedFiles[i]);
                    }
                    return false;
                });


            }
        };
    });
})();