(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castRecommendResource', ['$resource', function($resource) {
        return $resource('', {},
            {
                get: {
                    method:'GET',
                    url:'/enterprise/api/cast-recommend/getInputRecommend',
                    param: {
                        modelId:'@modelId',
                        jobId:'@jobId'
                    }
                },
                getCast: {
                    method:'GET',
                    url:'/enterprise/api/cast-recommend',
                    param: {
                        modelId:'@modelId',
                        jobId:'@jobId'
                    }
                },
                getCastList: {
                    method:'GET',
                    url:'/enterprise/api/cast-recommend/list',
                    param: {
                        jobId:'@jobId'
                    }
                },
                recommendCast: {
                    method: 'POST',
                    url: '/enterprise/api/cast-recommend/sendCastRecommendToClient',
                    transformRequest: function (data) {

                        var workStartTime = data.data.workStartTime;
                        var workEndTime = data.data.workEndTime;
                        var contractStartTime = data.data.contractStartTime;
                        var contractEndTime = data.data.contractEndTime;

                        var formData = new FormData();
                        formData.append("jobId", data.data.jobId);
                        formData.append("modelId", data.data.modelId);

                        if (workStartTime != null) {
                            formData.append("workStartTime", workStartTime.getFullYear() +
                                "-" + (workStartTime.getMonth() + 1) +
                                "-" + workStartTime.getDate() +
                                " " + workStartTime.getHours() +
                                ":" + workStartTime.getMinutes() +
                                ":" + workStartTime.getSeconds());
                        }
                        if (workEndTime != null) {
                            formData.append("workEndTime", workEndTime.getFullYear() +
                                "-" + (workEndTime.getMonth()+1) +
                                "-" + workEndTime.getDate() +
                                " " + workEndTime.getHours() +
                                ":" + workEndTime.getMinutes() +
                                ":" + workEndTime.getSeconds());
                        }

                        if (contractStartTime) {
                            formData.append("contractStartTime", contractStartTime.getFullYear() +
                                "-" + (contractStartTime.getMonth() + 1) +
                                "-" + contractStartTime.getDate());
                        }

                        if (contractEndTime) {
                            formData.append("contractEndTime", contractEndTime.getFullYear() +
                                "-" + (contractEndTime.getMonth() + 1) +
                                "-" + contractEndTime.getDate());
                        }

                        if (data.data.workTimeComment !== undefined) {
                            formData.append("workTimeComment", data.data.workTimeComment);
                        }

                        if (data.data.contractComment) {
                            formData.append("contractPeriodComment", data.data.contractComment);
                        }

                        if (data.data.appearanceFeeComment) {
                            formData.append("wageProposalComment", data.data.appearanceFeeComment);
                        }

                        if (data.data.appearanceFee) {
                            formData.append("wageProposal", data.data.appearanceFee);
                        }
                        if (data.data.otherComment) {
                            formData.append("others", data.data.otherComment);
                        }
                        if (data.data.freeAnswer1) {
                            formData.append("answer1", data.data.freeAnswer1);
                        }
                        if (data.data.freeAnswer2) {
                            formData.append("answer2", data.data.freeAnswer2);
                        }
                        if (data.data.freeAnswer3) {
                            formData.append("answer3", data.data.freeAnswer3);
                        }
                        if (data.data.freeAnswer4) {
                            formData.append("answer4", data.data.freeAnswer4);
                        }
                        if (data.data.freeAnswer5) {
                            formData.append("answer5", data.data.freeAnswer5);
                        }
                        if (data.data.image1) {
                            formData.append("image1", data.data.image1);
                        }
                        if (data.data.image2) {
                            formData.append("image2", data.data.image2);
                        }
                        if (data.data.movie) {
                            formData.append("video", data.data.movie);
                        }
                        if (data.data.introduction) {
                            formData.append("myAppeal", data.data.introduction);
                        }
                        if (data.data.videoUrl) {
                            formData.append("videoUrl", data.data.videoUrl);
                        }

                        return formData;
                    },
                    headers: {'Content-Type': undefined}
                }
            }
        );
    }]);
})();